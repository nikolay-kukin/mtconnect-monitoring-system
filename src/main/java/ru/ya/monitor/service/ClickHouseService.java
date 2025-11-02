package ru.ya.monitor.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import ru.ya.monitor.model.ClickHouseDataItem;
import ru.ya.monitor.model.MTConnectStreams;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@Slf4j
@Service
public class ClickHouseService {

    private final JdbcTemplate jdbcTemplate;
    private final BlockingQueue<ClickHouseDataItem> queue = new LinkedBlockingQueue<>();
    private final int BATCH_SIZE = 10;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public ClickHouseService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        // старт асинхронной обработки
        executor.submit(this::processQueue);
    }

    /**
     * Асинхронно добавляет все DataItem из MTConnectStreams в очередь
     */
    public void saveAsync(MTConnectStreams streams) {
        if (streams == null) return;

        for (MTConnectStreams.DeviceStream device : streams.getDeviceStreams()) {
            for (MTConnectStreams.ComponentStream component : device.getComponents()) {
                for (MTConnectStreams.DataItem di : component.getDataItems()) {
                    ClickHouseDataItem item = new ClickHouseDataItem(
                            device.getName(),
                            device.getUuid(),
                            component.getComponent(),
                            di.getDataItemId(),
                            di.getTimestamp(),
                            di.getType(),
                            di.getValue()
                    );
                    queue.offer(item);
                    log.debug("Queued DataItem {} for device {}", di.getDataItemId(), device.getUuid());
                }
            }
        }
    }

    /**
     * Постоянно обрабатывает очередь и вставляет батчами
     */
    private void processQueue() {
        List<ClickHouseDataItem> buffer = new ArrayList<>();
        try {
            while (true) {
                ClickHouseDataItem item = queue.poll(1, TimeUnit.SECONDS);
                if (item != null) buffer.add(item);

                if (buffer.size() >= BATCH_SIZE || (item == null && !buffer.isEmpty())) {
                    batchInsert(buffer);
                    buffer.clear();
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("ClickHouse batch processor interrupted");
        }
    }

    private void batchInsert(List<ClickHouseDataItem> buffer) {
        String sql = "INSERT INTO mtconnect_data " +
                "(ts_raw, device_name, device_uuid, device_component, data_item_id, data_value, data_type) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try {
            jdbcTemplate.batchUpdate(sql, buffer, buffer.size(), (ps, item) -> {
                ps.setString(1, item.getTsRaw() );       // оставляем оригинальный timestamp
                ps.setString(2, item.getDeviceName());
                ps.setString(3, item.getDeviceUuid());
                ps.setString(4, item.getDeviceComponent());
                ps.setString(5, item.getDataItemId());
                ps.setString(6, item.getDataValue());
                ps.setString(7, item.getDataType());
            });
            log.info("🟢 Batch inserted {} records to ClickHouse", buffer.size());
        } catch (Exception e) {
            log.error("❌ Failed batch insert: {}", e.getMessage(), e);
        }
    }
}