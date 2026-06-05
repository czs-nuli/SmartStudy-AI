package com.example.assistant.dto;

import java.time.LocalDateTime;

public class HealthStatus {

    private String status;
    private String service;
    private LocalDateTime time;

    public HealthStatus(String status, String service, LocalDateTime time) {
        this.status = status;
        this.service = service;
        this.time = time;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getService() { return service; }
    public void setService(String service) { this.service = service; }
    public LocalDateTime getTime() { return time; }
    public void setTime(LocalDateTime time) { this.time = time; }
}
