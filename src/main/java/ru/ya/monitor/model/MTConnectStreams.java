package ru.ya.monitor.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO для передачи потоков данных MTConnect.
 * <p>
 * Содержит заголовок и список потоков данных устройств с их компонентами.
 * </p>
 *
 * <h3>Структура:</h3>
 * <ul>
 *     <li>{@link #header} — Метаданные потока данных (время создания, версия).</li>
 *     <li>{@link #deviceStreams} — Список потоков данных устройств.</li>
 * </ul>
 *
 * <p>Используется для передачи данных с MTConnect серверов на фронтенд или в аналитические сервисы.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MTConnectStreams {

    /** Заголовок с метаданными потока. */
    private Header header;

    /** Список потоков данных устройств. */
    private List<DeviceStream> deviceStreams;

    /**
     * Метаданные потока данных MTConnect.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Header {

        /** Время создания потока данных в формате ISO 8601. */
        private String creationTime;

        /** Версия потока данных. */
        private String version;
    }

    /**
     * Поток данных одного устройства MTConnect.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceStream {

        /** Имя устройства. */
        private String name;

        /** UUID устройства, уникальный идентификатор. */
        private String uuid;

        /** Список компонент устройства с их потоками данных. */
        private List<ComponentStream> components = new ArrayList<>();
    }

    /**
     * Поток данных одного компонента устройства.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ComponentStream {

        /** Имя компонента устройства. */
        private String component;

        /** Список элементов данных компонента. */
        private List<DataItem> dataItems = new ArrayList<>();
    }

    /**
     * Один элемент данных компонента устройства (DataItem).
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DataItem {

        /** Идентификатор DataItem. */
        private String dataItemId;

        /** Значение DataItem. */
        private String value;

        /** Время события/данных в формате строки. */
        private String timestamp;

        /** Тип DataItem (например, "ALARM", "POSITION"). */
        private String type;
    }
}