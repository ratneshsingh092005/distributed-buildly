package com.ratnesh.distributedbuildly.workspaceservice.dto.project;

public record ProjectUpdateRequest(
        String name,
        Boolean isPublic
) {}

