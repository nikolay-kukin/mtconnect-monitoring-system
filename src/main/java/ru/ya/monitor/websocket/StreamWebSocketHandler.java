package ru.ya.monitor.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import ru.ya.monitor.model.MTConnectStreams;
import ru.ya.monitor.service.PollingService;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class StreamWebSocketHandler extends TextWebSocketHandler {

    private final Set<WebSocketSession> sessions = new CopyOnWriteArraySet<>();
    private final PollingService pollingService;
    private final ObjectMapper mapper = new ObjectMapper();

    public StreamWebSocketHandler(PollingService pollingService) {
        this.pollingService = pollingService;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, org.springframework.web.socket.CloseStatus status) {
        sessions.remove(session);
    }

    public void broadcast(MTConnectStreams streams) {
        if (streams == null) return;
        sessions.forEach(session -> {
            try {
                session.sendMessage(new TextMessage(mapper.writeValueAsString(streams)));
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}