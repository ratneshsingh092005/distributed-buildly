package com.ratnesh.distributedbuildly.intelligenceservice.service;


import com.ratnesh.distributedbuildly.intelligenceservice.dto.chat.ChatResponse;

import java.util.List;

public interface ChatService {

    List<ChatResponse> getProjectChatHistory(Long projectId);
}
