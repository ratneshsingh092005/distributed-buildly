package com.ratnesh.distributedbuildly.intelligenceservice.dto.chat;


import com.ratnesh.distributedbuildly.commonlib.enums.ChatEventType;

public record ChatEventResponse(
        Long id,
        ChatEventType type,
        Integer sequenceOrder,
        String content,
        String filePath,
        String metadata
) {
}
