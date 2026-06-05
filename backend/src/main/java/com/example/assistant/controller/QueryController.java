package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.common.UserContext;
import com.example.assistant.dto.QueryDTO;
import com.example.assistant.dto.QueryResponse;
import com.example.assistant.service.QueryService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/query")
public class QueryController {

    private final QueryService queryService;

    public QueryController(QueryService queryService) {
        this.queryService = queryService;
    }

    @PostMapping("/ask")
    public Result<QueryResponse> ask(@Valid @RequestBody QueryDTO dto) {
        return Result.success(queryService.query(UserContext.requireUserId(), dto));
    }

    @PostMapping(value = "/ask-stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter askStream(@Valid @RequestBody QueryDTO dto) {
        return queryService.queryStream(UserContext.requireUserId(), dto);
    }
}
