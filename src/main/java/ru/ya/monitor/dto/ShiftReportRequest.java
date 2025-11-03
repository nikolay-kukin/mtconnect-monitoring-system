package ru.ya.monitor.dto;

import lombok.Data;

@Data
public class ShiftReportRequest {
    private long startTime;      // UTC millis
    private long endTime;        // UTC millis
    private String operatorName; // ФИО оператора
}
