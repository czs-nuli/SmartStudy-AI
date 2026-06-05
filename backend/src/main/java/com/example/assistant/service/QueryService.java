package com.example.assistant.service;

import com.example.assistant.dto.QueryDTO;
import com.example.assistant.dto.QueryResponse;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface QueryService {

    QueryResponse query(Long userId, QueryDTO dto);

    SseEmitter queryStream(Long userId, QueryDTO dto);
}
