
package com.ratnesh.distributedbuildly.intelligenceservice.controller;

import com.ratnesh.distributedbuildly.intelligenceservice.dto.chat.ChatRequest;
import com.ratnesh.distributedbuildly.intelligenceservice.dto.chat.ChatResponse;
import com.ratnesh.distributedbuildly.intelligenceservice.dto.chat.StreamResponse;
import com.ratnesh.distributedbuildly.intelligenceservice.service.AiGenerationService;
import com.ratnesh.distributedbuildly.intelligenceservice.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/chat")
@Slf4j
public class ChatController {

    private final AiGenerationService aiGenerationService;
    private final ChatService chatService;

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StreamResponse>> streamChat(
            @RequestBody ChatRequest request,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authorization
    ) {

        return aiGenerationService.streamResponse(
                        request.message(),
                        request.projectId(),
                        authorization
                )
                .map(data -> ServerSentEvent.<StreamResponse>builder()
                        .data(data)
                        .build()
                );
    }


    @GetMapping("/projects/{projectId}")
    public ResponseEntity<List<ChatResponse>> getChatHistory(
            @PathVariable Long projectId
    ) {
        return ResponseEntity.ok(
                chatService.getProjectChatHistory(projectId)
        );
    }
}
