package ru.ya.monitor.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Модель одного элемента данных ClickHouse, соответствующего записи DataItem устройства.
 * <p>
 * Используется для хранения данных, полученных с MTConnect-агента или CNC-станка,
 * и последующей записи в ClickHouse.
 * </p>
 *
 * <h3>Поля:</h3>
 * <ul>
 *     <li>{@link #deviceName} — Читабельное имя устройства (например, "FANUC_SIM_01").</li>
 *     <li>{@link #deviceUuid} — UUID устройства, уникальный идентификатор потока данных.</li>
 *     <li>{@link #deviceComponent} — Компонент устройства (например, "Spindle").</li>
 *     <li>{@link #dataItemId} — Идентификатор DataItem в устройстве.</li>
 *     <li>{@link #tsRaw} — Оригинальный timestamp из XML, сохранённый как строка.</li>
 *     <li>{@link #dataType} — Тип DataItem (например, "ALARM", "POSITION").</li>
 *     <li>{@link #dataValue} — Значение DataItem.</li>
 * </ul>
 *
 * <h3>Пример использования:</h3>
 * <pre>
 * ClickHouseDataItem item = new ClickHouseDataItem(
 *     "FANUC_SIM_01",
 *     "uuid-1234",
 *     "Spindle",
 *     "ALARM_01",
 *     "1698723456789",
 *     "ALARM",
 *     "ACTIVE"
 * );
 * </pre>
 *
 * <p>Объекты этого класса обычно передаются в сервисы для пакетной записи в ClickHouse
 * или преобразуются в DTO для экспорта в Excel/PDF.</p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClickHouseDataItem {

    /** Читабельное имя устройства. */
    private String deviceName;

    /** UUID устройства, уникальный идентификатор потока данных. */
    private String deviceUuid;

    /** Компонент устройства (например, "Spindle"). */
    private String deviceComponent;

    /** Идентификатор DataItem. */
    private String dataItemId;

    /** Оригинальный timestamp из XML. */
    private String tsRaw;

    /** Тип DataItem (например, "ALARM"). */
    private String dataType;

    /** Значение DataItem. */
    private String dataValue;
}