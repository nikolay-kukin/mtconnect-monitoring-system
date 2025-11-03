package ru.ya.monitor.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.ya.monitor.dto.ShiftReportRequest;
import ru.ya.monitor.service.ShiftReportService;

@RestController
@RequestMapping("/api/report")
@RequiredArgsConstructor
public class ShiftReportController {

    private final ShiftReportService reportService;

    @PostMapping(value = "/shift", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generateShiftReport(@RequestBody ShiftReportRequest request) {
        byte[] pdf = reportService.generateShiftReport(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "shift-report.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }
}