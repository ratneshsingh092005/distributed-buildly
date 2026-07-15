package com.ratnesh.distributedbuildly.intelligenceservice.service.impl;


import com.ratnesh.distributedbuildly.commonlib.security.AuthUtil;
import com.ratnesh.distributedbuildly.intelligenceservice.dto.chat.ChatResponse;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatMessage;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatSession;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatSessionId;
import com.ratnesh.distributedbuildly.intelligenceservice.mapper.ChatMapper;
import com.ratnesh.distributedbuildly.intelligenceservice.repository.ChatMessageRepository;
import com.ratnesh.distributedbuildly.intelligenceservice.repository.ChatSessionRepository;
import com.ratnesh.distributedbuildly.intelligenceservice.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j

public class ChatServiceImpl implements ChatService {
    private final ChatSessionRepository chatSessionRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final AuthUtil authUtil;
    private final ChatMapper chatMapper;

    @Override
    public List<ChatResponse> getProjectChatHistory(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        ChatSession chatSession = chatSessionRepository.getReferenceById(new ChatSessionId(projectId,userId));

        List<ChatMessage> chatMessageList = chatMessageRepository.findByChatSession(chatSession);
        return chatMapper.toChatResponse(chatMessageList);

    }
}
