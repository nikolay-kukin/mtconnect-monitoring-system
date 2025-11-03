package ru.ya.monitor.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import ru.ya.monitor.websocket.StreamWebSocketHandler;

/**
 * Конфигурация WebSocket-соединений приложения.
 * <p>
 * Этот класс отвечает за регистрацию обработчиков WebSocket-подключений
 * и активацию поддержки WebSocket в Spring-контексте.
 * <p>
 * В рамках текущего проекта используется для потоковой передачи данных
 * от источника (например, MTConnect) к фронтенду в реальном времени.
 *
 * <h3>Назначение:</h3>
 * <ul>
 *     <li>Активирует поддержку WebSocket через {@link EnableWebSocket};</li>
 *     <li>Регистрирует обработчик {@link StreamWebSocketHandler} по пути {@code /ws/streams};</li>
 *     <li>Разрешает подключения с любых доменов (через {@code setAllowedOrigins("*")}).</li>
 * </ul>
 *
 * <p><b>Безопасность:</b> в продуктивной среде рекомендуется ограничить список допустимых источников
 * вместо использования подстановки {@code *}.</p>
 *
 * @see StreamWebSocketHandler — основной обработчик сообщений WebSocket
 * @see org.springframework.web.socket.config.annotation.WebSocketConfigurer
 * @see org.springframework.web.socket.config.annotation.EnableWebSocket
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    /** Обработчик входящих и исходящих WebSocket-сообщений. */
    private final StreamWebSocketHandler handler;

    /**
     * Конструктор с ленивой инициализацией обработчика.
     * <p>
     * Используется аннотация {@link Lazy}, чтобы избежать
     * циклических зависимостей при старте контекста.
     *
     * @param handler экземпляр {@link StreamWebSocketHandler}, обрабатывающий соединения.
     */
    public WebSocketConfig(@Lazy StreamWebSocketHandler handler) {
        this.handler = handler;
    }

    /**
     * Регистрирует обработчик WebSocket по пути {@code /ws/streams}.
     * <p>
     * Разрешает подключения с любых источников (для удобства разработки).
     *
     * @param registry реестр, в который добавляется WebSocket-обработчик.
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(handler, "/ws/streams").setAllowedOrigins("*");
    }
}