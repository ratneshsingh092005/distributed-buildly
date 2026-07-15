package com.ratnesh.distributedbuildly.intelligenceservice.repository;

import com.ratnesh.distributedbuildly.intelligenceservice.entity.ChatEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatEventRepository extends JpaRepository<ChatEvent,Long> {
}
