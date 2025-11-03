package ru.ya.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Главный класс Spring Boot приложения для мониторинга MTConnect устройств.
 *
 * <p>Функционал приложения включает:</p>
 * <ul>
 *     <li>Периодический опрос MTConnect источников</li>
 *     <li>Сохранение данных в ClickHouse</li>
 *     <li>Выгрузку данных в Excel и PDF отчёты</li>
 *     <li>Трансляцию данных в реальном времени на фронтенд через WebSocket</li>
 * </ul>
 *
 * <p>Аннотации:</p>
 * <ul>
 *     <li>{@link SpringBootApplication} — конфигурация Spring Boot, включающая автоконфигурацию и сканирование компонентов</li>
 *     <li>{@link EnableScheduling} — разрешает использование аннотаций {@link org.springframework.scheduling.annotation.Scheduled}</li>
 * </ul>
 *
 * <p>Запуск приложения производится методом {@link #main(String[])}.</p>
 */
@SpringBootApplication
@EnableScheduling
public class MonitorApplication {

    /**
     * Точка входа в Spring Boot приложение.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        SpringApplication.run(MonitorApplication.class, args);
    }
}