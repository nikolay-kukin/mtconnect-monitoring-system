package ru.ya.monitor.dto;

import lombok.Data;

@Data
public class SourceConfigDto {
    private String host;       // например: "localhost"
    private int port;          // например: 5050
    private String path;       // например: "/current"
    private int intervalSec;   // например: 10
}
