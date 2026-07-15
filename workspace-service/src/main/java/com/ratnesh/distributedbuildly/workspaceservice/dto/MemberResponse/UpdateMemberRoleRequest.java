package com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse;

import com.ratnesh.distributedbuildly.commonlib.enums.ProjectRole;
import jakarta.validation.constraints.NotNull;

public record UpdateMemberRoleRequest(
        @NotNull
        ProjectRole role
) {
}
