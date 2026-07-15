package com.ratnesh.distributedbuildly.intelligenceservice.mapper;

import com.ratnesh.distributedbuildly.intelligenceservice.dto.chat.ChatResponse;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatMessage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ChatMapper {
    List<ChatResponse> toChatResponse(List<ChatMessage> chatMessageList);
}
