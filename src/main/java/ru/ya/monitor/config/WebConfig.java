package ru.ya.monitor.config;

import lombok.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;


/**
 * Конфигурация веб-уровня приложения.
 * <p>
 * Отвечает за настройку политики <b>CORS (Cross-Origin Resource Sharing)</b>,
 * позволяя фронтенду безопасно обращаться к REST API.
 * <p>
 * Разрешённые хост и порт фронтенда задаются через параметры:
 * <ul>
 *     <li>{@code frontend.host} — хост, на котором работает клиент;</li>
 *     <li>{@code frontend.port} — порт фронтенд-приложения.</li>
 * </ul>
 *
 * Пример конфигурации в <code>application.properties</code>:
 * <pre>
 * frontend.host=localhost
 * frontend.port=3000
 * </pre>
 *
 * Данный класс регистрирует бин {@link WebMvcConfigurer},
 * который применяется ко всем REST эндпоинтам (путь {@code /**}).
 * Разрешены методы {@code GET, POST, PUT, DELETE, OPTIONS}.
 *
 * <p><b>Назначение:</b> избежать ошибок CORS при обращении фронтенда
 * к API из браузера во время разработки и на продакшене.</p>
 */
@Configuration
public class WebConfig {

    /** Хост фронтенд-приложения (например, {@code localhost}). */
    @Value("${frontend.host}")
    private String frontendHost;

    /** Порт фронтенд-приложения (например, {@code 3000}). */
    @Value("${frontend.port}")
    private String frontendPort;

    /** Список разрешённых HTTP-методов для CORS. */
    private final String[] allowedMethods = {"GET", "POST", "PUT", "DELETE", "OPTIONS"};

    /**
     * Создаёт и настраивает {@link WebMvcConfigurer} для разрешения CORS-запросов
     * от заданного фронтенда.
     * <p>
     * Формирует строку разрешённого источника вида {@code http://host:port},
     * применяемую ко всем путям API.
     *
     * @return настроенный {@link WebMvcConfigurer}, применяемый глобально.
     */
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                String allowedOrigin = "http://" + frontendHost + ":" + frontendPort;
                registry.addMapping("/**")
                        .allowedOrigins(allowedOrigin)
                        .allowedMethods(allowedMethods)
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}