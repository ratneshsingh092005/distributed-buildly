package com.ratnesh.distributedbuildly.workspaceservice.dto.project;

import jakarta.validation.constraints.NotBlank;

public record ProjectRequest(
        @NotBlank
        String name,
        boolean isPublic
) {
}
