package ru.ya.monitor.dto;

import lombok.Data;

/**
 * DTO-запрос для генерации сменного отчёта (PDF).
 * <p>
 * Используется при обращении к REST-эндпоинту {@code /api/report/shift}.
 * Содержит параметры временного диапазона и информацию об операторе.
 * </p>
 *
 * <h3>Назначение:</h3>
 * <ul>
 *     <li>Передача временного диапазона смены ({@link #startTime}, {@link #endTime});</li>
 *     <li>Указание имени оператора для включения в заголовок отчёта ({@link #operatorName});</li>
 *     <li>Используется сервисом {@code ShiftReportService} для формирования PDF-документа.</li>
 * </ul>
 *
 * <h3>Пример JSON-запроса:</h3>
 * <pre>
 * {
 *   "startTime": 1730628300000,
 *   "endTime": 1730657100000,
 *   "operatorName": "Иванов Иван Иванович"
 * }
 * </pre>
 *
 * <h3>Пример вызова через cURL:</h3>
 * <pre>
 * curl -X POST http://localhost:8080/api/report/shift \\
 *      -H "Content-Type: application/json" \\
 *      -o shift-report.pdf \\
 *      -d '{"startTime":1730628300000,"endTime":1730657100000,"operatorName":"Иванов Иван Иванович"}'
 * </pre>
 *
 * <p><b>Примечание:</b> значения {@code startTime} и {@code endTime} передаются
 * в миллисекундах UTC, чтобы обеспечить корректное сопоставление данных из ClickHouse
 * и отображение временных меток в отчёте независимо от локального часового пояса.</p>
 *
 * @see ru.ya.monitor.service.ShiftReportService
 * @see ru.ya.monitor.controller.UnifiedController
 */
@Data
public class ShiftReportRequest {
    /** Начало смены в миллисекундах UTC. */
    private long startTime;

    /** Конец смены в миллисекундах UTC. */
    private long endTime;

    /** ФИО оператора, для отображения в отчёте. */
    private String operatorName;
}
