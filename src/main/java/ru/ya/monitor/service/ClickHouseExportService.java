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

/**
 * Сервис для экспорта данных устройств из ClickHouse в Excel.
 * <p>
 * Выполняет выборку данных из таблицы <code>mtconnect_data</code> по UUID устройства
 * и временным диапазонам, и формирует XLSX-файл для скачивания.
 * </p>
 * <p>
 * Логирование осуществляется через SLF4J.
 * </p>
 *
 * <p>Пример использования:</p>
 * <pre>{@code
 * byte[] excelBytes = clickHouseExportService.exportToExcel("FANUC_SIM_01", startMillis, endMillis);
 * }</pre>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ClickHouseExportService {

    /** JdbcTemplate для работы с ClickHouse. */
    private final JdbcTemplate jdbcTemplate;

    /**
     * Выгрузка данных устройства в Excel.
     * <p>
     * Формирует файл XLSX с колонками:
     * <ul>
     *     <li>device_name</li>
     *     <li>device_uuid</li>
     *     <li>component</li>
     *     <li>data_item_id</li>
     *     <li>timestamp</li>
     *     <li>type</li>
     *     <li>value</li>
     * </ul>
     * </p>
     *
     * @param deviceUuid UUID устройства (например, "FANUC_SIM_01")
     * @param startTs    Начало интервала выборки в UTC миллисекундах
     * @param endTs      Конец интервала выборки в UTC миллисекундах
     * @return Массив байт с готовым Excel-файлом
     * @throws IOException в случае ошибки записи в Excel
     */
    public byte[] exportToExcel(String deviceUuid, long startTs, long endTs) throws IOException {
        String sql = "SELECT device_name, device_uuid, device_component, data_item_id, ts_raw, data_type, data_value " +
                "FROM mtconnect_data " +
                "WHERE device_uuid = ? AND ts_raw BETWEEN ? AND ? " +
                "ORDER BY ts_raw";

        log.debug("Выполняется экспорт: device_uuid={}, ts_raw_1={}, ts_raw_2={}", deviceUuid, startTs, endTs);

        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, deviceUuid, startTs, endTs);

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
            row.createCell(0).setCellValue(rowMap.getOrDefault("device_name", "").toString());
            row.createCell(1).setCellValue(rowMap.getOrDefault("device_uuid", "").toString());
            row.createCell(2).setCellValue(rowMap.getOrDefault("device_component", "").toString());
            row.createCell(3).setCellValue(rowMap.getOrDefault("data_item_id", "").toString());
            row.createCell(4).setCellValue(rowMap.getOrDefault("ts_raw", "").toString());
            row.createCell(5).setCellValue(rowMap.getOrDefault("data_type", "").toString());
            row.createCell(6).setCellValue(rowMap.getOrDefault("data_value", "").toString());
        }

        for (int i = 0; i < columns.length; i++) {
            sheet.autoSizeColumn(i);
        }

        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        workbook.write(outputStream);
        workbook.close();

        log.info("Экспорт данных устройства {} завершен, строк: {}", deviceUuid, rows.size());

        return outputStream.toByteArray();
    }
}