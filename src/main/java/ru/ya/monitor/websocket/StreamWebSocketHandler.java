package ru.ya.monitor.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import ru.ya.monitor.model.FrontDeviceStream;
import ru.ya.monitor.model.MTConnectStreams;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * WebSocket handler для трансляции данных MTConnect устройств на фронтенд.
 *
 * <p>Функционал:</p>
 * <ul>
 *     <li>Подключение и отключение WebSocket сессий</li>
 *     <li>Хранение активных сессий в {@link CopyOnWriteArraySet}</li>
 *     <li>Broadcast данных в формате {@link FrontDeviceStream} для упрощённого отображения на фронте</li>
 * </ul>
 *
 * <p>Используется {@link ObjectMapper} для сериализации объектов в JSON.</p>
 *
 * <p>Пример использования:</p>
 * <pre>{@code
 * @Autowired
 * private StreamWebSocketHandler wsHandler;
 *
 * wsHandler.broadcast(mtConnectStreams);
 * }</pre>
 */
@Component
public class StreamWebSocketHandler extends TextWebSocketHandler {
    private static final Logger log = LoggerFactory.getLogger(StreamWebSocketHandler.class);

    /** Активные WebSocket-сессии */
    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();

    /** JSON-сериализатор */
    private final ObjectMapper mapper = new ObjectMapper();

    /** Конструктор по умолчанию. */
    public StreamWebSocketHandler() { }

    /**
     * Вызывается после установления нового WebSocket соединения.
     *
     * @param session новая WebSocket-сессия
     * @throws Exception исключение при обработке соединения
     */
    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
        sessions.add(session);
        log.info("WebSocket session added: {}", session.getId());
    }

    /**
     * Вызывается после закрытия WebSocket-сессии.
     *
     * @param session закрытая сессия
     * @param status  статус закрытия
     */
    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session,
                                      @NonNull org.springframework.web.socket.CloseStatus status) {
        sessions.remove(session);
        log.info("WebSocket session removed: {}", session.getId());
    }

    /**
     * Трансляция MTConnect данных всем подключённым WebSocket сессиям.
     *
     * <p>Метод преобразует {@link MTConnectStreams} в упрощённую модель {@link FrontDeviceStream},
     * которая удобна для отображения на фронтенде.</p>
     *
     * @param streams данные MTConnect для трансляции
     */
    public void broadcast(MTConnectStreams streams) {
        if (streams == null) return;

        // Маппинг устройств и данных в DTO для фронта
        List<FrontDeviceStream.DeviceStream> frontDevices = streams.getDeviceStreams().stream().map(device -> {
            List<FrontDeviceStream.DataItem> items = new ArrayList<>();
            for (var component : device.getComponents()) {
                for (var di : component.getDataItems()) {
                    items.add(new FrontDeviceStream.DataItem(
                            di.getDataItemId(),
                            di.getValue(),
                            di.getTimestamp(),
                            di.getType()
                    ));
                }
            }
            return new FrontDeviceStream.DeviceStream(device.getName(), device.getUuid(), items);
        }).toList();

        FrontDeviceStream payload = new FrontDeviceStream(
                new FrontDeviceStream.Header(
                        streams.getHeader().getCreationTime(),
                        streams.getHeader().getVersion()
                ),
                frontDevices
        );

        log.info("Broadcasting {} devices to {} sessions", frontDevices.size(), sessions.size());

        for (WebSocketSession session : sessions) {
            try {
                session.sendMessage(new TextMessage(mapper.writeValueAsString(payload)));
                log.debug("Sent message to session {}", session.getId());
            } catch (Exception e) {
                log.error("Failed to send WebSocket message to session {}", session.getId(), e);
            }
        }
    }
}