package ru.ya.monitor.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import ru.ya.monitor.dto.SourceConfigDto;
import ru.ya.monitor.model.FrontDeviceStream;
import ru.ya.monitor.model.MTConnectStreams;
import ru.ya.monitor.websocket.StreamWebSocketHandler;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@RequiredArgsConstructor
public class PollingService {

    private final XmlParseService parser;
    private final StreamWebSocketHandler wsHandler;
    private final ClickHouseService clickHouseService;

    private final AtomicReference<SourceTask> currentTask = new AtomicReference<>();
    private final WebClient client = WebClient.builder().build();

    @Getter
    private SourceConfigDto currentConfig;

    /**
     * Настройка источника MTConnect
     */
    public void configure(String host, int port, String path, int intervalSec) {
        SourceTask task = new SourceTask(host, port, path, intervalSec);
        currentTask.set(task);
        currentConfig = new SourceConfigDto(host, port, path, intervalSec);

        log.info("🟢 Source configured: http://{}:{}{} ({} sec)", host, port, path, intervalSec);
    }

    /**
     * Периодический опрос источника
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

                        // Отправка на фронт через WebSocket
                        wsHandler.broadcast(streams);

                        // Асинхронная запись в ClickHouse
                        clickHouseService.saveAsync(streams);
                    }
                }, err -> log.error("❌ Error polling {}: {}", url, err.getMessage()));
    }

    private static class SourceTask {
        final String host;
        final int port;
        final String path;
        final int intervalSec;
        long lastRun = 0L;

        SourceTask(String host, int port, String path, int intervalSec) {
            this.host = host;
            this.port = port;
            this.path = path;
            this.intervalSec = intervalSec;
        }
    }
}