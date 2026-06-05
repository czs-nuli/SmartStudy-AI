package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.HealthStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/system")
public class SystemController {

    @GetMapping("/health")
    public Result<HealthStatus> health() {
        return Result.success(new HealthStatus("UP", "smartstudy-ai-backend", LocalDateTime.now()));
    }
}
