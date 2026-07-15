package com.ratnesh.distributedbuildly.intelligenceservice.dto.chat;

public record ChatRequest(
        String message,
        Long projectId
) {
}
