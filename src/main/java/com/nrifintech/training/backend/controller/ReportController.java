package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.RouteReportDTO;
import com.nrifintech.training.backend.dto.RouteSlotReportDTO;
import com.nrifintech.training.backend.exception.InvalidReportDatesException;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import com.nrifintech.training.backend.service.ReportService;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JRException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/report")
@RequiredArgsConstructor
public class ReportController {
    private final ReportService reportService;

    @GetMapping(value = "/slot")
    protected ResponseEntity<List<RouteSlotReportDTO>> getRouteSlotReport(
            @RequestParam(value = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate
    ) throws InvalidReportDatesException {
        return ResponseEntity.ok(reportService.generateRouteSlotReport(startDate, endDate));
    }

    @GetMapping(value = "/slot/{routeId}")
    protected ResponseEntity<RouteSlotReportDTO> getRouteSlotReportByRoute(
            @PathVariable(value = "routeId") Long routeId,
            @RequestParam(value = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate
    ) throws InvalidReportDatesException, RouteNotFoundException {
        return ResponseEntity.ok(reportService.getRouteSlotReportByRoute(startDate, endDate, routeId));
    }

    @GetMapping(value = "/slot/{routeId}/pdf")
    protected ResponseEntity<byte[]> generateRouteSlotReportPDF(
            @RequestParam(value = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @PathVariable(value = "routeId") Long routeId
    ) throws InvalidReportDatesException, RouteNotFoundException, JRException {
        ByteArrayOutputStream pdf = reportService.generateSlotReportPDF(startDate, endDate, routeId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf.toByteArray());
    }

    @GetMapping(value = "/slot/{routeId}/xlsx")
    protected ResponseEntity<byte[]> generateRouteSlotReportXLS(
            @RequestParam(value = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate,
            @PathVariable(value = "routeId") Long routeId
    ) throws InvalidReportDatesException, RouteNotFoundException, IOException {
        ByteArrayOutputStream xls = reportService.generateSlotReportXLSX(startDate, endDate, routeId);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "report.xlsx");
        return ResponseEntity.ok()
                .headers(headers)
                .body(xls.toByteArray());
    }

    @GetMapping(value = "/route")
    protected ResponseEntity<List<RouteReportDTO>> getRouteReport(
            @RequestParam(value = "startDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(value = "endDate") @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate
    ) throws InvalidReportDatesException {
        return ResponseEntity.ok(reportService.generateRouteReport(startDate, endDate));
    }
}
