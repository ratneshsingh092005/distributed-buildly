package com.ratnesh.distributedbuildly.intelligenceservice.dto.chat;


import com.ratnesh.distributedbuildly.commonlib.enums.MessageRole;

import java.time.Instant;
import java.util.List;

public record ChatResponse(
        Long id,
        MessageRole role,
        List<ChatEventResponse> events,
        String content,
        Integer tokensUsed,
        Instant createdAt
) {
}
