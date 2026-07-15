package com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse;


import com.ratnesh.distributedbuildly.commonlib.enums.ProjectRole;

import java.time.Instant;

public record MemberResponse(
        Long userId,
        String username,
        String name,
        ProjectRole projectRole,
        Instant invitedAt
) {
}
