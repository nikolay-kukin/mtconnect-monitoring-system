package ru.ya.monitor.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ya.monitor.dto.ClickHouseExportRequest;
import ru.ya.monitor.service.ClickHouseExportService;

@RestController
@RequestMapping("/api/export")
@RequiredArgsConstructor
public class ClickHouseExportController {

    private final ClickHouseExportService exportService;

    @PostMapping("/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestBody ClickHouseExportRequest request) throws Exception {
        byte[] excel = exportService.exportToExcel(request.getDeviceUuid(), request.getStartTime(), request.getEndTime());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"device_data.xlsx\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excel);
    }
}