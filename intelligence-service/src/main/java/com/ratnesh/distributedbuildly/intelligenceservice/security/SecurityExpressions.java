
package com.ratnesh.distributedbuildly.intelligenceservice.security;

import com.ratnesh.distributedbuildly.commonlib.enums.ProjectPermission;
import com.ratnesh.distributedbuildly.intelligenceservice.client.WorkspaceClient;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.stereotype.Component;

@Component("security")
@RequiredArgsConstructor
@Slf4j
public class SecurityExpressions {

    private final WorkspaceClient workspaceClient;

    private boolean hasPermission(
            Long projectId,
            ProjectPermission projectPermission,
            String authorization
    ) {

        try {
            return workspaceClient.checkPermission(
                    projectId,
                    projectPermission,
                    authorization
            );

        } catch (FeignException.Unauthorized e) {

            throw new CredentialsExpiredException(
                    "JWT token is expired or invalid",
                    e
            );

        } catch (FeignException.Forbidden e) {

            return false;

        } catch (FeignException e) {

            log.error(
                    "Workspace Service permission check failed. ProjectId: {}, Permission: {}, Status: {}",
                    projectId,
                    projectPermission,
                    e.status(),
                    e
            );

            throw new IllegalStateException(
                    "Unable to verify project permission",
                    e
            );
        }
    }

    public boolean canViewProject(Long projectId, String authorization) {
        return hasPermission(
                projectId,
                ProjectPermission.VIEW,
                authorization
        );
    }

    public boolean canEditProject(Long projectId, String authorization) {
        return hasPermission(
                projectId,
                ProjectPermission.EDIT,
                authorization
        );
    }

    public boolean canDeleteProject(Long projectId, String authorization) {
        return hasPermission(
                projectId,
                ProjectPermission.DELETE,
                authorization
        );
    }

    public boolean canViewMembers(Long projectId, String authorization) {
        return hasPermission(
                projectId,
                ProjectPermission.VIEW_MEMBERS,
                authorization
        );
    }

    public boolean canManageMembers(Long projectId, String authorization) {
        return hasPermission(
                projectId,
                ProjectPermission.MANAGE_MEMBERS,
                authorization
        );
    }
}
