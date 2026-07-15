package com.ratnesh.distributedbuildly.workspaceservice.dto.project;


import java.time.Instant;

public record ProjectResponse(
    Long id,
    String name,
    Instant createdAt,
    Instant updatedAt
){
}
