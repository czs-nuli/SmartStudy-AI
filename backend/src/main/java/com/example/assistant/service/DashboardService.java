package com.example.assistant.service;

import com.example.assistant.dto.DashboardStats;

public interface DashboardService {

    DashboardStats stats(Long userId);
}
