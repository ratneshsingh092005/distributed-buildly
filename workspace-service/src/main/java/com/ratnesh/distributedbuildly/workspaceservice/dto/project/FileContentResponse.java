package com.ratnesh.distributedbuildly.workspaceservice.dto.project;

public record FileContentResponse(
        String path,
        String content
) {
}
