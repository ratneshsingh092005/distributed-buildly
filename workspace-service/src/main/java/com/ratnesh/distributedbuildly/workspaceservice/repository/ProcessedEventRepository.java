package com.ratnesh.distributedbuildly.workspaceservice.repository;

import com.ratnesh.distributedbuildly.workspaceservice.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ProcessedEventRepository extends JpaRepository<ProcessedEvent, String> {
}
