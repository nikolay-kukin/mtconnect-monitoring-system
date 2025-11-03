package ru.ya.monitor.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import ru.ya.monitor.dto.SourceConfigDto;
import ru.ya.monitor.model.MTConnectStreams;
import ru.ya.monitor.websocket.StreamWebSocketHandler;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Сервис для периодического опроса источника MTConnect, трансформации XML и
 * дальнейшей передачи данных на фронтенд и ClickHouse.
 *
 * <p>Основные функции:</p>
 * <ul>
 *     <li>Конфигурация источника данных (host, port, path, интервал опроса)</li>
 *     <li>Периодический опрос источника с использованием {@link WebClient}</li>
 *     <li>Парсинг XML через {@link XmlParseService}</li>
 *     <li>Отправка данных через {@link StreamWebSocketHandler}</li>
 *     <li>Асинхронная запись данных в ClickHouse через {@link ClickHouseService}</li>
 * </ul>
 *
 * <p>Пример использования:</p>
 * <pre>{@code
 * pollingService.configure("localhost", 5050, "/current", 3);
 * }</pre>
 *
 * @since 1.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PollingService {

    /** Сервис для парсинга XML из MTConnect */
    private final XmlParseService parser;

    /** WebSocket-хэндлер для трансляции данных на фронтенд */
    private final StreamWebSocketHandler wsHandler;

    /** Сервис для асинхронной записи данных в ClickHouse */
    private final ClickHouseService clickHouseService;

    /** Текущая задача опроса источника */
    private final AtomicReference<SourceTask> currentTask = new AtomicReference<>();

    /** HTTP клиент для запросов к источнику */
    private final WebClient client = WebClient.builder().build();

    /** Текущая конфигурация источника */
    @Getter
    private SourceConfigDto currentConfig;

    /**
     * Настройка источника MTConnect.
     *
     * @param host       Хост источника (например "localhost")
     * @param port       Порт источника (например 5050)
     * @param path       Путь к XML потоку (например "/current")
     * @param intervalSec Интервал опроса в секундах
     */
    public void configure(String host, int port, String path, int intervalSec) {
        SourceTask task = new SourceTask(host, port, path, intervalSec);
        currentTask.set(task);
        currentConfig = new SourceConfigDto(host, port, path, intervalSec);

        log.info("Source configured: http://{}:{}{} ({} sec)", host, port, path, intervalSec);
    }

    /**
     * Периодический опрос источника MTConnect.
     * <p>
     * Интервал опроса определяется {@link SourceTask#intervalSec}.
     * После получения XML:
     * <ul>
     *     <li>Парсит его в {@link MTConnectStreams}</li>
     *     <li>Отправляет данные на фронтенд через WebSocket</li>
     *     <li>Асинхронно сохраняет данные в ClickHouse</li>
     * </ul>
     * </p>
     */
    @Scheduled(fixedRate = 1000)
    public void poll() {
        SourceTask task = currentTask.get();
        if (task == null) return;

        long now = System.currentTimeMillis();
        if (now - task.lastRun < task.intervalSec * 1000L) return;
        task.lastRun = now;

        String url = "http://" + task.host + ":" + task.port + task.path;

        client.get().uri(url)
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(xml -> {
                    MTConnectStreams streams = parser.parse(xml);
                    if (streams != null) {
                        log.info("📡 {} devices received at {}",
                                streams.getDeviceStreams().size(),
                                streams.getHeader().getCreationTime());

                        wsHandler.broadcast(streams);
                        clickHouseService.saveAsync(streams);
                    }
                }, err -> log.error("Error polling {}: {}", url, err.getMessage()));
    }

    /**
     * Внутренний класс для хранения конфигурации текущего источника.
     */
    private static class SourceTask {
        /** Хост источника */
        final String host;

        /** Порт источника */
        final int port;

        /** Путь к потоку XML */
        final String path;

        /** Интервал опроса в секундах */
        final int intervalSec;

        /** Последнее время запуска опроса в миллисекундах */
        long lastRun = 0L;

        SourceTask(String host, int port, String path, int intervalSec) {
            this.host = host;
            this.port = port;
            this.path = path;
            this.intervalSec = intervalSec;
        }
    }
}