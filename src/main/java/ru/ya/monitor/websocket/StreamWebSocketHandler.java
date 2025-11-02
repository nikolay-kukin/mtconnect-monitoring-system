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

@Component
public class StreamWebSocketHandler extends TextWebSocketHandler {
    private static final Logger log = LoggerFactory.getLogger(StreamWebSocketHandler.class);
    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final ObjectMapper mapper = new ObjectMapper();

    public StreamWebSocketHandler() {
    }

    @Override
    public void afterConnectionEstablished(@NonNull WebSocketSession session) throws Exception {
        sessions.add(session);
        log.info("WebSocket session added: {}", session.getId());
    }

    @Override
    public void afterConnectionClosed(@NonNull WebSocketSession session,
                                      @NonNull org.springframework.web.socket.CloseStatus status) {
        sessions.remove(session);
    }

    public void broadcast(MTConnectStreams streams) {
        if (streams == null) return;

        // Маппим устройства и данные в упрощённую DTO для фронта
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