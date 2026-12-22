
package com.ratnesh.distributedbuildly.intelligenceservice.service.impl;

import com.ratnesh.distributedbuildly.commonlib.enums.ChatEventStatus;
import com.ratnesh.distributedbuildly.commonlib.enums.ChatEventType;
import com.ratnesh.distributedbuildly.commonlib.enums.MessageRole;
import com.ratnesh.distributedbuildly.commonlib.event.FileStoreRequestEvent;
import com.ratnesh.distributedbuildly.commonlib.security.AuthUtil;
import com.ratnesh.distributedbuildly.intelligenceservice.client.WorkspaceClient;
import com.ratnesh.distributedbuildly.intelligenceservice.dto.chat.StreamResponse;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatEvent;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatMessage;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatSession;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatSessionId;
import com.ratnesh.distributedbuildly.intelligenceservice.llm.LlmResponseParser;
import com.ratnesh.distributedbuildly.intelligenceservice.llm.PromptUtils;
import com.ratnesh.distributedbuildly.intelligenceservice.llm.advisors.FileTreeContextAdvisor;
import com.ratnesh.distributedbuildly.intelligenceservice.llm.tools.CodeGenerationTools;
import com.ratnesh.distributedbuildly.intelligenceservice.repository.ChatEventRepository;
import com.ratnesh.distributedbuildly.intelligenceservice.repository.ChatMessageRepository;
import com.ratnesh.distributedbuildly.intelligenceservice.repository.ChatSessionRepository;
import com.ratnesh.distributedbuildly.intelligenceservice.repository.UsageLogRepository;
import com.ratnesh.distributedbuildly.intelligenceservice.service.AiGenerationService;
import com.ratnesh.distributedbuildly.intelligenceservice.service.UsageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiGenerationServiceImpl implements AiGenerationService {

    private final AuthUtil authUtil;
    private final ChatClient chatClient;
    private final FileTreeContextAdvisor fileTreeContextAdvisor;
    private final LlmResponseParser llmResponseParser;
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final ChatEventRepository chatEventRepository;
    private final UsageLogRepository usageLogRepository;
    private final UsageService usageService;
    private final WorkspaceClient workspaceClient;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Override
    @PreAuthorize("@security.canEditProject(#projectId, #authorization)")
    public Flux<StreamResponse> streamResponse(
            String userMessage,
            Long projectId,
            String authorization
    ) {

        usageService.checkDailyTokensUsage();

        Long userId = authUtil.getCurrentUserId();

        ChatSession chatSession =
                createChatSessionIfNotExists(projectId, userId);

        Map<String, Object> advisorParams = Map.of(
                "userId", userId,
                "projectId", projectId,
                "authorization", authorization
        );

        StringBuilder fullResponseBuffer = new StringBuilder();

        CodeGenerationTools codeGenerationTools =
                new CodeGenerationTools(
                        projectId,
                        workspaceClient,
                        authorization
                );

        long startTime = System.currentTimeMillis();

        AtomicReference<Long> endTime =
                new AtomicReference<>(0L);

        AtomicReference<Usage> usageRef =
                new AtomicReference<>();

        return chatClient.prompt()
                .system(PromptUtils.CODE_GENERATION_SYSTEM_PROMPT)
                .user(userMessage)
                .tools(codeGenerationTools)
                .advisors(advisorSpec -> {
                    advisorSpec.params(advisorParams);
                    advisorSpec.advisors(fileTreeContextAdvisor);
                })
                .stream()
                .chatResponse()

                // Collect generated content and token usage.
                .doOnNext(response -> {

                    if (response == null) {
                        log.debug("Received null ChatResponse");
                        return;
                    }

                    if (response.getResult() != null
                            && response.getResult().getOutput() != null) {

                        String content = response.getResult()
                                .getOutput()
                                .getText();

                        if (content != null && !content.isEmpty()) {

                            if (endTime.get() == 0) {
                                endTime.set(System.currentTimeMillis());
                            }

                            fullResponseBuffer.append(content);
                        }
                    }

                    if (response.getMetadata() != null
                            && response.getMetadata().getUsage() != null) {

                        usageRef.set(response.getMetadata().getUsage());
                    }
                })

                // Finalize chat after successful stream completion.
                .doOnComplete(() -> {

                    Schedulers.boundedElastic().schedule(() -> {

                        long completedAt = endTime.get() == 0
                                ? System.currentTimeMillis()
                                : endTime.get();

                        long duration =
                                (completedAt - startTime) / 1000;

                        try {
                            finalizeChats(
                                    userMessage,
                                    chatSession,
                                    fullResponseBuffer.toString(),
                                    duration,
                                    usageRef.get(),
                                    userId
                            );

                        } catch (Exception exception) {

                            log.error(
                                    "Error while finalizing chat for projectId: {}",
                                    projectId,
                                    exception
                            );
                        }
                    });
                })

                .doOnError(error -> {
                    log.error(
                            "Error during streaming for projectId: {}",
                            projectId,
                            error
                    );
                })

                // Safely skip responses without generated text.
                .<StreamResponse>handle((response, sink) -> {

                    if (response == null
                            || response.getResult() == null
                            || response.getResult().getOutput() == null) {
                        return;
                    }

                    String text = response.getResult()
                            .getOutput()
                            .getText();

                    if (text != null && !text.isEmpty()) {
                        sink.next(new StreamResponse(text));
                    }
                });
    }

    private void finalizeChats(
            String userMessage,
            ChatSession chatSession,
            String fullText,
            Long duration,
            Usage usage,
            Long userId
    ) {

        Long projectId = chatSession.getId().getProjectId();

        if (usage != null) {
            usageService.recordTokenUsage(
                    chatSession.getId().getUserId(),
                    usage.getTotalTokens()
            );
        }

        int promptTokens = usage != null
                ? usage.getPromptTokens()
                : 0;

        int completionTokens = usage != null
                ? usage.getCompletionTokens()
                : 0;

        chatMessageRepository.save(
                ChatMessage.builder()
                        .chatSession(chatSession)
                        .role(MessageRole.USER)
                        .content(userMessage)
                        .tokensUsed(promptTokens)
                        .build()
        );

        ChatMessage assistantChatMessage =
                ChatMessage.builder()
                        .role(MessageRole.ASSISTANT)
                        .content("Assistant Message here...")
                        .chatSession(chatSession)
                        .tokensUsed(completionTokens)
                        .build();

        assistantChatMessage =
                chatMessageRepository.save(assistantChatMessage);

        List<ChatEvent> chatEventList =
                llmResponseParser.parseChatEvents(
                        fullText,
                        assistantChatMessage
                );

        chatEventList.add(
                0,
                ChatEvent.builder()
                        .type(ChatEventType.THOUGHT)
                        .status(ChatEventStatus.CONFIRMED)
                        .chatMessage(assistantChatMessage)
                        .content("Thought for " + duration + "s")
                        .sequenceOrder(0)
                        .build()
        );

        chatEventList.stream()
                .filter(event ->
                        event.getType() == ChatEventType.FILE_EDIT
                )
                .forEach(event -> {

                    String sagaId = UUID.randomUUID().toString();

                    event.setSagaId(sagaId);

                    FileStoreRequestEvent requestEvent =
                            new FileStoreRequestEvent(
                                    projectId,
                                    sagaId,
                                    event.getFilePath(),
                                    event.getContent(),
                                    userId
                            );

                    kafkaTemplate.send(
                            "file-storage-request-event",
                            "project-" + projectId,
                            requestEvent
                    );
                });

        chatEventRepository.saveAll(chatEventList);
    }

    private ChatSession createChatSessionIfNotExists(
            Long projectId,
            Long userId
    ) {

        ChatSessionId chatSessionId =
                new ChatSessionId(projectId, userId);

        ChatSession chatSession =
                chatSessionRepository.findById(chatSessionId)
                        .orElse(null);

        if (chatSession == null) {

            chatSession = ChatSession.builder()
                    .id(chatSessionId)
                    .build();

            chatSession =
                    chatSessionRepository.save(chatSession);
        }

        return chatSession;
    }
}
