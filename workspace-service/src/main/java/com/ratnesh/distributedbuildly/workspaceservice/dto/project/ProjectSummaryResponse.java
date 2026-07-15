package com.ratnesh.distributedbuildly.workspaceservice.dto.project;


import com.ratnesh.distributedbuildly.commonlib.enums.ProjectRole;

import java.time.Instant;

public record ProjectSummaryResponse(
        Long id,
        String name,
        Instant createdAt,
        Instant updatedAt,
        ProjectRole role
) {
}
