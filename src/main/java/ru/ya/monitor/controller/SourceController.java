package ru.ya.monitor.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import ru.ya.monitor.dto.SourceConfigDto;
import ru.ya.monitor.service.PollingService;

@RestController
@RequestMapping("/api/source")
@RequiredArgsConstructor
public class SourceController {

    private final PollingService pollingService;

    @PostMapping("/configure")
    public String configure(@RequestBody SourceConfigDto dto) {
        pollingService.configure(dto.getHost(), dto.getPort(), dto.getPath(), dto.getIntervalSec());
        return "Source configured: http://" + dto.getHost() + ":" + dto.getPort() + dto.getPath();
    }

    @GetMapping("/current")
    public SourceConfigDto getCurrentConfig() {
        return pollingService.getCurrentConfig();
    }
}