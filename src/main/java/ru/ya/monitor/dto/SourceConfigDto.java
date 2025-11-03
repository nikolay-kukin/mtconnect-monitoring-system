package ru.ya.monitor.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * DTO-конфигурация источника данных (MTConnect-агент, станок и т.п.).
 * <p>
 * Используется при обращении к REST-эндпоинтам для задания параметров подключения
 * к внешнему источнику телеметрии (например, CNC-серверу или MTConnect-агенту).
 * </p>
 *
 * <h3>Назначение:</h3>
 * <ul>
 *     <li>Определяет параметры подключения к источнику данных ({@link #host}, {@link #port}, {@link #path});</li>
 *     <li>Задаёт частоту опроса данных ({@link #intervalSec});</li>
 *     <li>Передаётся в контроллер {@code UnifiedController} для настройки потоковой передачи данных в WebSocket или ClickHouse.</li>
 * </ul>
 *
 * <h3>Пример JSON-запроса:</h3>
 * <pre>
 * {
 *   "host": "localhost",
 *   "port": 5050,
 *   "path": "/current",
 *   "intervalSec": 10
 * }
 * </pre>
 *
 * <h3>Пример вызова через cURL:</h3>
 * <pre>
 * curl -X POST http://localhost:8080/api/stream/start \\
 *      -H "Content-Type: application/json" \\
 *      -d '{"host":"localhost","port":5050,"path":"/current","intervalSec":10}'
 * </pre>
 *
 * <p><b>Примечание:</b> поле {@code intervalSec} задаёт интервал опроса источника данных
 * в секундах. Значение должно быть положительным, чтобы обеспечить корректный тайминг потоков.</p>
 *
 * @see ru.ya.monitor.controller.UnifiedController
 * @see ru.ya.monitor.service.PollingService
 */
@Data
@AllArgsConstructor
public class SourceConfigDto {
    /** Хост источника данных, например {@code "localhost"}. */
    private String host;

    /** Порт источника данных, например {@code 5050}. */
    private int port;

    /** Относительный путь запроса, например {@code "/current"}. */
    private String path;

    /** Интервал опроса данных в секундах. */
    private int intervalSec;
}
