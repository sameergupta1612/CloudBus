package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.RouteReportDTO;
import com.nrifintech.training.backend.dto.RouteSlotReportDTO;
import com.nrifintech.training.backend.exception.InvalidReportDatesException;
import com.nrifintech.training.backend.exception.RouteNotFoundException;
import com.nrifintech.training.backend.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import net.sf.jasperreports.engine.JRException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayOutputStream;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Test Controller", description = "Test controller for admin")
@SecurityRequirement(name = "BearerAuth")
public class AdminTestController {
    @Operation(
            summary = "Test",
            description = "Test endpoint for admin",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Test successful"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Forbidden")
            }
    )
    @GetMapping(value = "/test")
    protected ResponseEntity<String> test() {
        return ResponseEntity.ok("Hello, Admin!");
    }
}
