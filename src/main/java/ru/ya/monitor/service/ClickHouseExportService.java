package ru.ya.monitor.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class ClickHouseExportService {
    private final JdbcTemplate jdbcTemplate;

    /**
     * Выгрузка данных устройства из ClickHouse в Excel
     *
     * @param deviceUuid UUID устройства
     * @param startTs    Начало интервала, UTC millis
     * @param endTs      Конец интервала, UTC millis
     * @return Массив байт с Excel-файлом
     */
    public byte[] exportToExcel(String deviceUuid, long startTs, long endTs) throws IOException {
        String sql = "SELECT device_name, device_uuid, device_component, data_item_id, ts_raw, data_type, data_value " +
                "FROM mtconnect_data " +
                "WHERE device_uuid = ? AND ts_raw BETWEEN ? AND ? " +
                "ORDER BY ts_raw";

        log.warn("device_uuid={}, ts_raw_1={}, ts_raw_2={}", deviceUuid, startTs, endTs);

        // Прямо передаем millis
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                sql,
                deviceUuid,
                startTs,
                endTs
        );

        log.warn("rows = {}", rows);

        // Создаем Excel
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Device Data");

        String[] columns = {"device_name", "device_uuid", "component", "data_item_id", "timestamp", "type", "value"};
        Row header = sheet.createRow(0);
        for (int i = 0; i < columns.length; i++) {
            header.createCell(i).setCellValue(columns[i]);
        }

        int rowIdx = 1;
        for (Map<String, Object> rowMap : rows) {
            Row row = sheet.createRow(rowIdx++);
            row.createCell(0).setCellValue(rowMap.get("device_name") != null ? rowMap.get("device_name").toString() : "");
            row.createCell(1).setCellValue(rowMap.get("device_uuid") != null ? rowMap.get("device_uuid").toString() : "");
            row.createCell(2).setCellValue(rowMap.get("device_component") != null ? rowMap.get("device_component").toString() : "");
            row.createCell(3).setCellValue(rowMap.get("data_item_id") != null ? rowMap.get("data_item_id").toString() : "");
            row.createCell(4).setCellValue(rowMap.get("ts_raw") != null ? rowMap.get("ts_raw").toString() : "");
            row.createCell(5).setCellValue(rowMap.get("data_type") != null ? rowMap.get("data_type").toString() : "");
            row.createCell(6).setCellValue(rowMap.get("data_value") != null ? rowMap.get("data_value").toString() : "");
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        return outputStream.toByteArray();
    }
}