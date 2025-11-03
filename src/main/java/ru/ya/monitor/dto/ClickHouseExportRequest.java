package ru.ya.monitor.dto;

import lombok.Data;

/**
 * DTO-запрос для экспорта данных устройства из ClickHouse.
 * <p>
 * Используется контроллером экспорта для передачи параметров временного диапазона
 * и идентификатора устройства, данные которого требуется выгрузить.
 * <p>
 * Формат данных соответствует требованиям бэкенда и фронтенда, обеспечивая
 * корректное взаимодействие при выгрузке отчётов в Excel.
 *
 * <h3>Назначение:</h3>
 * <ul>
 *     <li>Передача уникального идентификатора устройства ({@link #deviceUuid});</li>
 *     <li>Задание временного диапазона в миллисекундах UTC ({@link #startTime}, {@link #endTime});</li>
 *     <li>Используется сервисом {@code ClickHouseExportService} для формирования Excel-файла.</li>
 * </ul>
 *
 * <h3>Пример JSON-запроса:</h3>
 * <pre>
 * {
 *   "deviceUuid": "FANUC_SIM_01",
 *   "startTime": 1730582400000,
 *   "endTime": 1730668800000
 * }
 * </pre>
 *
 * <h3>Пример вызова через cURL:</h3>
 * <pre>
 * curl -X POST http://localhost:8080/api/export/excel \\
 *      -H "Content-Type: application/json" \\
 *      -d '{"deviceUuid":"FANUC_SIM_01","startTime":1730582400000,"endTime":1730668800000}'
 * </pre>
 *
 * <p><b>Важно:</b> значения {@code startTime} и {@code endTime} передаются в UTC миллисекундах,
 * чтобы избежать проблем с локальными часовыми поясами при анализе данных.</p>
 *
 * @see ru.ya.monitor.service.ClickHouseExportService
 * @see ru.ya.monitor.controller.UnifiedController
 */
@Data
public class ClickHouseExportRequest {
    /** Уникальный идентификатор устройства (например, {@code FANUC_SIM_01}). */
    private String deviceUuid;

    /** Начальное время выборки данных в UTC миллисекундах. */
    private long startTime;

    /** Конечное время выборки данных в UTC миллисекундах. */
    private long endTime;
}