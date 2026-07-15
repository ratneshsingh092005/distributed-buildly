package com.ratnesh.distributedbuildly.intelligenceservice.repository;

import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatSession;
import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatSessionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository

public interface ChatSessionRepository extends JpaRepository<ChatSession, ChatSessionId> {
}
