package ru.ya.monitor.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClickHouseDataItem {
    private String deviceName;
    private String deviceUuid;
    private String deviceComponent;
    private String dataItemId;
    private String tsRaw;      // оригинальный timestamp из XML
    private String dataType;   // type
    private String dataValue;  // value
}
