package ru.ya.monitor.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO для передачи данных устройств на фронтенд.
 * <p>
 * Содержит заголовок и список потоков данных устройств.
 * </p>
 *
 * <h3>Структура:</h3>
 * <ul>
 *     <li>{@link #header} — Метаданные потока данных (время создания, версия).</li>
 *     <li>{@link #deviceStreams} — Список потоков данных отдельных устройств.</li>
 * </ul>
 *
 * <h3>Пример использования:</h3>
 * <pre>
 * FrontDeviceStream stream = new FrontDeviceStream();
 * stream.setHeader(new FrontDeviceStream.Header("2025-11-03T12:00:00", "1.0"));
 * </pre>
 *
 * <p>Объекты этого класса используются для передачи данных в UI, где каждая сущность
 * DeviceStream отображается как отдельный блок с данными DataItem.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FrontDeviceStream {

    /** Заголовок с метаданными потока. */
    private Header header;

    /** Список потоков данных устройств. */
    private List<DeviceStream> deviceStreams;

    /**
     * Метаданные потока данных.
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
     * Поток данных одного устройства.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DeviceStream {

        /** Имя устройства. */
        private String name;

        /** UUID устройства, уникальный идентификатор. */
        private String uuid;

        /** Список элементов данных устройства. */
        private List<DataItem> dataItems;
    }

    /**
     * Один элемент данных устройства (DataItem).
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