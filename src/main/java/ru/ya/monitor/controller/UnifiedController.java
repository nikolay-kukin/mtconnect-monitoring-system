package ru.ya.monitor.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ya.monitor.dto.ClickHouseExportRequest;
import ru.ya.monitor.dto.ShiftReportRequest;
import ru.ya.monitor.dto.SourceConfigDto;
import ru.ya.monitor.service.ClickHouseExportService;
import ru.ya.monitor.service.PollingService;
import ru.ya.monitor.service.ShiftReportService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(
        name = "MTConnect API",
        description = "Единая точка входа для экспорта, отчётов и конфигурации источников данных"
)
public class UnifiedController {

    private final ClickHouseExportService exportService;
    private final ShiftReportService reportService;
    private final PollingService pollingService;

    @Operation(
            summary = "Экспорт данных устройства в Excel",
            description = "Позволяет выгрузить исторические данные устройства из ClickHouse за указанный период времени.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Файл Excel успешно сформирован",
                            content = @Content(mediaType = "application/octet-stream")),
                    @ApiResponse(responseCode = "400", description = "Некорректные параметры запроса"),
                    @ApiResponse(responseCode = "500", description = "Ошибка при формировании Excel-файла")
            }
    )
    @PostMapping("/export/excel")
    public ResponseEntity<byte[]> exportExcel(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Параметры запроса для выгрузки данных",
                    content = @Content(schema = @Schema(implementation = ClickHouseExportRequest.class))
            )
            @RequestBody ClickHouseExportRequest request
    ) throws Exception {
        byte[] excel = exportService.exportToExcel(request.getDeviceUuid(), request.getStartTime(), request.getEndTime());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"device_data.xlsx\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excel);
    }

    @Operation(
            summary = "Формирование сменного отчёта (PDF)",
            description = "Генерирует PDF-отчёт о прошедшей смене на основе переданных параметров времени и статистики.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "PDF успешно сформирован",
                            content = @Content(mediaType = "application/pdf")),
                    @ApiResponse(responseCode = "400", description = "Ошибка в параметрах отчёта"),
                    @ApiResponse(responseCode = "500", description = "Ошибка при формировании PDF")
            }
    )
    @PostMapping(value = "/report/shift", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> generateShiftReport(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Данные для формирования сменного отчёта",
                    content = @Content(schema = @Schema(implementation = ShiftReportRequest.class))
            )
            @RequestBody ShiftReportRequest request
    ) {
        byte[] pdf = reportService.generateShiftReport(request);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "shift-report.pdf");

        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    @Operation(
            summary = "Настройка подключения к источнику MTConnect",
            description = "Применяет параметры подключения к MTConnect-серверу (адрес, порт, путь, интервал опроса).",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Конфигурация применена успешно"),
                    @ApiResponse(responseCode = "500", description = "Ошибка при применении конфигурации")
            }
    )
    @PostMapping("/source/configure")
    public String configure(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Параметры подключения к MTConnect-источнику",
                    content = @Content(schema = @Schema(implementation = SourceConfigDto.class))
            )
            @RequestBody SourceConfigDto dto
    ) {
        pollingService.configure(dto.getHost(), dto.getPort(), dto.getPath(), dto.getIntervalSec());
        return "Source configured: http://" + dto.getHost() + ":" + dto.getPort() + dto.getPath();
    }

    @Operation(
            summary = "Получение текущей конфигурации источника",
            description = "Возвращает активные параметры подключения к MTConnect-серверу.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Текущая конфигурация успешно получена",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = SourceConfigDto.class))),
                    @ApiResponse(responseCode = "500", description = "Ошибка при получении конфигурации")
            }
    )
    @GetMapping("/source/current")
    public SourceConfigDto getCurrentConfig() {
        return pollingService.getCurrentConfig();
    }
}
