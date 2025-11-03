package ru.ya.monitor.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@Configuration
public class ClickHouseConfig {

    @Value("${clickhouse.host:clickhouse}")
    private String host;

    @Value("${clickhouse.port:8123}") // HTTP порт по умолчанию
    private int port;

    @Value("${clickhouse.username:default}")
    private String username;

    @Value("${clickhouse.password:}")
    private String password;

    @Bean
    public DataSource clickHouseDataSource() {
        // HTTP протокол
        String url = String.format(
                "jdbc:clickhouse://%s:%d/default?compress=true&socket_timeout=30000&max_execution_time=60",
                host, port
        );

        DriverManagerDataSource ds = new DriverManagerDataSource();
        ds.setDriverClassName("com.clickhouse.jdbc.ClickHouseDriver");
        ds.setUrl(url);
        ds.setUsername(username);
        ds.setPassword(password);
        return ds;
    }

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
        } catch (Exception e) {
            System.err.println("⚠️ Ошибка при инициализации таблицы ClickHouse: " + e.getMessage());
        }

        return jdbcTemplate;
    }
}