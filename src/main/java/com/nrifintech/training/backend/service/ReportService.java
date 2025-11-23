package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.dto.RouteReportDTO;
import com.nrifintech.training.backend.dto.RouteSlotReportDTO;
import com.nrifintech.training.backend.dto.SlotReportDTO;
import com.nrifintech.training.backend.exception.InvalidReportDatesException;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import com.nrifintech.training.backend.jasper.model.SlotReport;
import com.nrifintech.training.backend.mapper.RouteMapper;
import com.nrifintech.training.backend.mapper.SlotMapper;
import com.nrifintech.training.backend.model.Route;
import com.nrifintech.training.backend.model.Slot;
import com.nrifintech.training.backend.projection.BookingSummaryByRoute;
import com.nrifintech.training.backend.projection.BookingSummaryBySlot;
import com.nrifintech.training.backend.repository.BookingRepository;
import com.nrifintech.training.backend.repository.RouteRepository;
import com.nrifintech.training.backend.repository.SlotRepository;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.engine.export.JRPdfExporter;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleOutputStreamExporterOutput;
import net.sf.jasperreports.export.SimplePdfExporterConfiguration;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReportService {
    SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy HH_mm_ss");
    private final List<String> XLS_HEADERS = List.of("Slot Start Time", "Average Seat Occupancy Percentage", "Total Revenue", "Average Cancellation Rate");
    @Value("${report.template.path}")
    private String TEMPLATE_PATH;
    @Value("${report.template.slot_report}")
    private String SLOT_REPORT_TEMPLATE;
    @Value("${report.pdf.destination.path}")
    private String PDF_DESTINATION_PATH;
    @Value("${report.xlsx.destination.path}")
    private String XLS_DESTINATION_PATH;
    private final RouteRepository routeRepository;
    private final SlotRepository slotRepository;
    private final BookingRepository bookingRepository;
    private final RouteMapper routeMapper;
    private final SlotMapper slotMapper;

    public List<RouteSlotReportDTO> generateRouteSlotReport(LocalDate startDate, LocalDate endDate) throws InvalidReportDatesException {
        if (startDate.isAfter(endDate)) {
            throw new InvalidReportDatesException();
        }

        List<BookingSummaryBySlot> reports = bookingRepository.getBookingSummaryBySlot(
                startDate,
                endDate
        );
        List<Route> routes = routeRepository.findAll();
        List<RouteSlotReportDTO> report = new ArrayList<>();

        for (Route route: routes) {
            List<SlotReportDTO> slotReports = new ArrayList<>();
            for (Slot slot: route.getSlots()) {
                reports.stream()
                        .filter(projection -> projection.getSlotId().equals(slot.getId()))
                        .findFirst()
                        .ifPresent(slotReport -> slotReports.add(
                                SlotReportDTO.builder()
                                        .slot(slotMapper.toDTO(slot))
                                        .averageSeatOccupancyPercentage(slotReport.getAverageSeatOccupancyPercentage())
                                        .totalRevenue(slotReport.getTotalRevenue())
                                        .averageCancellationRate(slotReport.getAverageCancellationRate())
                                        .build()
                                )
                        );
            }
            report.add(
                    RouteSlotReportDTO.builder()
                            .route(routeMapper.toDTO(route))
                            .slotReports(slotReports)
                            .build()
            );
        }
        return report;
    }

    public RouteSlotReportDTO getRouteSlotReportByRoute(LocalDate startDate, LocalDate endDate, Long routeId) throws RouteNotFoundException, InvalidReportDatesException {
        if (startDate.isAfter(endDate)) {
            throw new InvalidReportDatesException();
        }

        Route route = routeRepository.findById(routeId).orElseThrow(RouteNotFoundException::new);
        List<BookingSummaryBySlot> reports = bookingRepository.getBookingSummaryBySlotWithRouteId(
                routeId,
                startDate,
                endDate
        );

        return RouteSlotReportDTO.builder()
                .route(routeMapper.toDTO(route))
                .slotReports(reports.stream()
                        .map(projection -> SlotReportDTO.builder()
                                .slot(slotMapper.toDTO(slotRepository.findById(projection.getSlotId()).orElse(null)))
                                .averageSeatOccupancyPercentage(projection.getAverageSeatOccupancyPercentage())
                                .totalRevenue(projection.getTotalRevenue())
                                .averageCancellationRate(projection.getAverageCancellationRate())
                                .build()
                        )
                        .toList()
                )
                .build();
    }

    public List<RouteReportDTO> generateRouteReport(LocalDate startDate, LocalDate endDate) throws InvalidReportDatesException {
        if (startDate.isAfter(endDate)) {
            throw new InvalidReportDatesException();
        }

        List<BookingSummaryByRoute> report = bookingRepository.getBookingSummaryByRoute(
                startDate,
                endDate
        );
        List<Route> routes = routeRepository.findAll();

        return routes.stream()
                .map(route -> RouteReportDTO.builder()
                        .route(routeMapper.toDTO(route))
                        .averageSeatOccupancyPercentage(report.stream()
                                .filter(projection -> projection.getRouteId().equals(route.getId()))
                                .findFirst()
                                .map(BookingSummaryByRoute::getAverageSeatOccupancyPercentage)
                                .orElse(0.0)
                        )
                        .totalRevenue(report.stream()
                                .filter(projection -> projection.getRouteId().equals(route.getId()))
                                .findFirst()
                                .map(BookingSummaryByRoute::getTotalRevenue)
                                .orElse(0.0)
                        )
                        .averageCancellationRate(report.stream()
                                .filter(projection -> projection.getRouteId().equals(route.getId()))
                                .findFirst()
                                .map(BookingSummaryByRoute::getAverageCancellationRate)
                                .orElse(0.0)
                        )
                        .build()
                )
                .toList();
    }

    public ByteArrayOutputStream generateSlotReportPDF(LocalDate startDate, LocalDate endDate, Long routeId) throws InvalidReportDatesException, RouteNotFoundException, JRException {
        RouteSlotReportDTO reportData = getRouteSlotReportByRoute(startDate, endDate, routeId);
        String templatePath = TEMPLATE_PATH + "/" + SLOT_REPORT_TEMPLATE;
        String destinationPath = PDF_DESTINATION_PATH;
        String fileName = "slot_report_" + reportData.getRoute().getName() + "_" + formatter.format(new Date()) + ".pdf";
        fileName = fileName.replaceAll(" ", "_");

        Map<String, Object> parameters = new HashMap<>();

        Date start = Date.from(startDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        Date end = Date.from(endDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
        parameters.put("startDate", start);
        parameters.put("endDate", end);
        parameters.put("routeName", reportData.getRoute().getName());

        List<SlotReport> slotReports = reportData
                .getSlotReports()
                .stream()
                .map(slotReportDTO -> SlotReport.builder()
                        .slotStartTime(new Time(
                                slotReportDTO.getSlot().getStartTime().getHour(),
                                slotReportDTO.getSlot().getStartTime().getMinute(),
                                0)
                        )
                        .averageSeatOccupancyPercentage(slotReportDTO.getAverageSeatOccupancyPercentage())
                        .totalRevenue(slotReportDTO.getTotalRevenue())
                        .averageCancellationRate(slotReportDTO.getAverageCancellationRate())
                        .build())
                .toList();

        JRBeanCollectionDataSource routeSlotAnalysisDataSet = new JRBeanCollectionDataSource(slotReports);
        parameters.put("routeSlotAnalysisDataSet", routeSlotAnalysisDataSet);

        JasperReport report = JasperCompileManager.compileReport(templatePath);
        JasperPrint print = JasperFillManager.fillReport(report, parameters, new JREmptyDataSource());
        JasperExportManager.exportReportToPdfFile(print, destinationPath + "/" + fileName);

        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        JRPdfExporter exporter = new JRPdfExporter();
        SimplePdfExporterConfiguration configuration = new SimplePdfExporterConfiguration();
        exporter.setConfiguration(configuration);
        exporter.setExporterInput(new SimpleExporterInput(print));
        exporter.setExporterOutput(new SimpleOutputStreamExporterOutput(byteArrayOutputStream));
        exporter.exportReport();
        return byteArrayOutputStream;
    }

    public ByteArrayOutputStream generateSlotReportXLSX(
            LocalDate startDate,
            LocalDate endDate,
            Long routeId
    ) throws InvalidReportDatesException, RouteNotFoundException, IOException {
        RouteSlotReportDTO reportData = getRouteSlotReportByRoute(startDate, endDate, routeId);

        String fileName = "slot_report_" + reportData.getRoute().getName() + "_" + formatter.format(new Date());
        fileName = fileName.replaceAll(" ", "_");

        XSSFWorkbook workbook = new XSSFWorkbook();
        writeRouteSlotReportToXLS(reportData, workbook, XLS_DESTINATION_PATH + "/" + fileName + ".xlsx");
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        workbook.write(byteArrayOutputStream);
        workbook.close();
        return byteArrayOutputStream;
    }

    private void createHeaderRow(Sheet sheet, List<String> headers) {
        Row headerRow = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers.get(i));
        }
    }

    private void createDataRow(Sheet sheet, List<Object> data) {
        Row dataRow = sheet.createRow(sheet.getLastRowNum() + 1);
        for (int i = 0; i < data.size(); i++) {
            Cell cell = dataRow.createCell(i);
            if (data.get(i) instanceof LocalDateTime date) {
                Instant instant = date.atZone(TimeZone.getDefault().toZoneId()).toInstant();
                System.out.println(Date.from(instant));
                cell.setCellValue(Date.from(instant));
            } else if (data.get(i) instanceof String) {
                cell.setCellValue((String) data.get(i));
            } else if (data.get(i) instanceof Double) {
                cell.setCellValue((Double) data.get(i));
            }
        }
    }

    private void setHeaderStyle(Workbook workbook, Row row) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setBold(true);
        font.setFontHeightInPoints((short) 14);
        font.setColor(IndexedColors.WHITE.getIndex());
        style.setFont(font);
        style.setFillForegroundColor(IndexedColors.BLUE.getIndex());
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        for (int i = 0; i < row.getLastCellNum(); i++) {
            row.getCell(i).setCellStyle(style);
        }
    }

    private void setDataStyle(Workbook workbook, Row row) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setFontHeightInPoints((short) 12);
        style.setFont(font);
        for (int i = 0; i < row.getLastCellNum(); i++) {
            row.getCell(i).setCellStyle(style);
        }
    }

    private void autoSizeColumns(Sheet sheet) {
        for (int i = 0; i < sheet.getRow(0).getLastCellNum(); i++) {
            sheet.autoSizeColumn(i);
        }
    }

    private void writeWorkbook(XSSFWorkbook workbook, String fileName) throws IOException {
        FileOutputStream fileOut = new FileOutputStream(fileName);
        workbook.write(fileOut);
        fileOut.close();
    }

    private void writeRouteSlotReportToXLS(RouteSlotReportDTO reportData, XSSFWorkbook workbook, String fileName) throws IOException {
        Sheet sheet = workbook.createSheet(reportData.getRoute().getName());
        createHeaderRow(sheet, XLS_HEADERS);
        setHeaderStyle(workbook, sheet.getRow(0));
        int rowNum = 1;
        CellStyle timeStyle = workbook.createCellStyle();
        timeStyle.setDataFormat(workbook.getCreationHelper().createDataFormat().getFormat("h:mm AM/PM"));
        for (SlotReportDTO slotReport: reportData.getSlotReports()) {
            List<Object> data = new ArrayList<>();
            data.add(LocalDate.now().atTime(slotReport.getSlot().getStartTime().getHour(), slotReport.getSlot().getStartTime().getMinute()));
            data.add(String.valueOf(slotReport.getAverageSeatOccupancyPercentage()));
            data.add(String.valueOf(slotReport.getTotalRevenue()));
            data.add(String.valueOf(slotReport.getAverageCancellationRate()));
            createDataRow(sheet, data);
            setDataStyle(workbook, sheet.getRow(rowNum));
            sheet.getRow(rowNum).getCell(0).setCellStyle(timeStyle);
            rowNum++;
        }
        autoSizeColumns(sheet);
        writeWorkbook(workbook, fileName);
    }
}
