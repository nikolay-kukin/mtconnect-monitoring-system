package ru.ya.monitor.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

/**
 * Конфигурационный класс для настройки подключения к базе данных ClickHouse
 * и инициализации необходимых компонентов для работы приложения.
 * <p>
 * Содержит конфигурацию {@link DataSource} и {@link JdbcTemplate},
 * которые используются для выполнения SQL-запросов к ClickHouse.
 * <p>
 * При старте приложения автоматически создаёт таблицу <b>mtconnect_data</b>,
 * если она отсутствует.
 *
 * <p><b>Пример настроек в application.properties:</b></p>
 * <pre>
 * clickhouse.host=clickhouse
 * clickhouse.port=8123
 * clickhouse.username=default
 * clickhouse.password=
 * </pre>
 */
@Configuration
public class ClickHouseConfig {

    /** Логгер для вывода служебных сообщений и ошибок. */
    private static final Logger log = LoggerFactory.getLogger(ClickHouseConfig.class);

    /** Хост ClickHouse (по умолчанию — {@code clickhouse}). */
    @Value("${clickhouse.host:clickhouse}")
    private String host;

    /** HTTP-порт ClickHouse (по умолчанию — {@code 8123}). */
    @Value("${clickhouse.port:8123}")
    private int port;

    /** Имя пользователя ClickHouse (по умолчанию — {@code default}). */
    @Value("${clickhouse.username:default}")
    private String username;

    /** Пароль пользователя ClickHouse (по умолчанию — пустой). */
    @Value("${clickhouse.password:}")
    private String password;

    /**
     * Создаёт и настраивает {@link DataSource} для подключения к ClickHouse.
     * Используется HTTP-протокол и стандартный JDBC-драйвер ClickHouse.
     *
     * @return экземпляр {@link DataSource}, готовый к использованию.
     */
    @Bean
    public DataSource clickHouseDataSource() {
        String url = String.format(
                "jdbc:clickhouse://%s:%d/default?compress=true&socket_timeout=30000&max_execution_time=60",
                host, port
        );

        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("com.clickhouse.jdbc.ClickHouseDriver");
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);

        log.info("ClickHouse DataSource инициализирован: {}", url);
        return ds;
    }

    /**
     * Создаёт {@link JdbcTemplate} для работы с ClickHouse и проверяет
     * наличие таблицы <b>mtconnect_data</b>, создавая её при необходимости.
     *
     * @param clickHouseDataSource источник данных ClickHouse.
     * @return экземпляр {@link JdbcTemplate}.
     */
    @Bean
    public JdbcTemplate clickHouseJdbcTemplate(DataSource clickHouseDataSource) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(clickHouseDataSource);

        try {
            String createTableSql = """
                    CREATE TABLE IF NOT EXISTS mtconnect_data
                (
                    device_name String,
                    device_uuid String,
                    device_component String,
                    data_item_id String,
                    ts_raw UInt64,        -- оригинальный timestamp из XML
                    data_type String,     -- тип dataItem
                    data_value String     -- значение dataItem
                )
                ENGINE = MergeTree()
                ORDER BY (device_uuid, data_item_id);
                """;
            jdbcTemplate.execute(createTableSql);
            log.info("Таблица mtconnect_data успешно инициализирована в ClickHouse.");
        } catch (Exception e) {
            log.error("⚠Ошибка при инициализации таблицы ClickHouse: {}", e.getMessage(), e);
        }

        return jdbcTemplate;
    }
}