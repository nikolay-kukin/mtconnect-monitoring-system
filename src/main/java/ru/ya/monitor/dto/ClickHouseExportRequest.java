package ru.ya.monitor.dto;

import lombok.Data;

@Data
public class ClickHouseExportRequest {
    private String deviceUuid;  // DeviceStream uuid="FANUC_SIM_01"
    private long startTime;   // UTC millis
    private long endTime;     // UTC millis
}