package com.ratnesh.distributedbuildly.intelligenceservice.service;

import com.ratnesh.distributedbuildly.intelligenceservice.dto.chat.StreamResponse;
import reactor.core.publisher.Flux;

public interface AiGenerationService {
    Flux<StreamResponse> streamResponse(String userMessage, Long projectId, String authorization);
}
