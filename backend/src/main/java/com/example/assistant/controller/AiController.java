package com.example.assistant.controller;

import com.example.assistant.common.Result;
import com.example.assistant.dto.AiStatus;
import com.example.assistant.service.AiAdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiAdminService aiAdminService;

    public AiController(AiAdminService aiAdminService) {
        this.aiAdminService = aiAdminService;
    }

    @GetMapping("/status")
    public Result<AiStatus> status() {
        return Result.success(aiAdminService.currentStatus());
    }

    @PostMapping("/refresh-embeddings")
    public Result<Map<String, Object>> refreshEmbeddings() {
        int updated = aiAdminService.refreshAllChunkEmbeddings();
        return Result.success(Map.of(
                "updatedChunkCount", updated,
                "message", updated == 0 ? "当前没有需要重建的文本块" : "Embedding 已重建完成"));
    }
}
