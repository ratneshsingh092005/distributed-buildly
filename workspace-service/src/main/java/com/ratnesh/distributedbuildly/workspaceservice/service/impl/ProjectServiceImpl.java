package com.ratnesh.distributedbuildly.workspaceservice.service.impl;

import com.ratnesh.distributedbuildly.commonlib.dto.PlanDto;
import com.ratnesh.distributedbuildly.commonlib.enums.ProjectPermission;
import com.ratnesh.distributedbuildly.commonlib.enums.ProjectRole;
import com.ratnesh.distributedbuildly.commonlib.error.BadRequestException;
import com.ratnesh.distributedbuildly.commonlib.error.ResourceNotFoundException;
import com.ratnesh.distributedbuildly.commonlib.security.AuthUtil;
import com.ratnesh.distributedbuildly.workspaceservice.client.AccountClient;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectRequest;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectSummaryResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectUpdateRequest;
import com.ratnesh.distributedbuildly.workspaceservice.entity.Project;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMember;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMemberId;
import com.ratnesh.distributedbuildly.workspaceservice.mapper.ProjectMapper;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectMemberRepository;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectRepository;
import com.ratnesh.distributedbuildly.workspaceservice.security.SecurityExpressions;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectService;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectTemplateService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
public class ProjectServiceImpl implements ProjectService {

    AuthUtil authUtil;
    ProjectMapper projectMapper;
    ProjectRepository projectRepository;
    ProjectMemberRepository projectMemberRepository;
    ProjectTemplateService projectTemplateService;
    AccountClient accountClient;
    SecurityExpressions securityExpressions;

    @Override
    public List<ProjectSummaryResponse> getUserProjects() {

        Long userId = authUtil.getCurrentUserId();

        List<ProjectRepository.ProjectWithRole> projects =
                projectRepository.findAllProjectAccessibleByUser(userId);

        return projects.stream()
                .map(project ->
                        projectMapper.toProjectSummaryResponse(
                                project.getProject(),
                                project.getRole()
                        )
                )
                .toList();
    }

    @Override
    @PreAuthorize("@security.canViewProject(#projectId)")
    public ProjectSummaryResponse getUserProjectById(Long projectId) {

        Long userId = authUtil.getCurrentUserId();

        ProjectRepository.ProjectWithRole projectWithRole =
                getAccessibleProjectWithRole(projectId, userId);

        return projectMapper.toProjectSummaryResponse(
                projectWithRole.getProject(),
                projectWithRole.getRole()
        );
    }

    @Override
    @Transactional
    public ProjectResponse createProject(ProjectRequest request) {

        if (!canCreateNewProject()) {
            throw new BadRequestException(
                    "User cannot create a new project with current plan, Upgrade plan now"
            );
        }

        Long ownerUserId = authUtil.getCurrentUserId();

        Project project = Project.builder()
                .name(request.name())
                .isPublic(request.isPublic())
                .build();

        project = projectRepository.save(project);

        ProjectMemberId projectMemberId =
                new ProjectMemberId(project.getId(), ownerUserId);

        ProjectMember projectMember = ProjectMember.builder()
                .id(projectMemberId)
                .projectRole(ProjectRole.OWNER)
                .acceptedAt(Instant.now())
                .project(project)
                .build();

        projectMemberRepository.save(projectMember);

        projectTemplateService.initializeProjectFromTemplate(project.getId());

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getCreatedAt(),
                project.getUpdatedAt(),
                ProjectRole.OWNER
        );
    }

    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    @Transactional
    public ProjectResponse updateProject(
            Long projectId,
            ProjectUpdateRequest request
    ) {

        Long userId = authUtil.getCurrentUserId();

        ProjectRepository.ProjectWithRole projectWithRole =
                getAccessibleProjectWithRole(projectId, userId);

        Project project = projectWithRole.getProject();
        ProjectRole role = projectWithRole.getRole();

        project.setName(request.name());
        project.setIsPublic(request.isPublic());

        project = projectRepository.save(project);

        return new ProjectResponse(
                project.getId(),
                project.getName(),
                project.getCreatedAt(),
                project.getUpdatedAt(),
                role
        );
    }

    @Override
    @PreAuthorize("@security.canDeleteProject(#projectId)")
    @Transactional

    public void softDelete(Long projectId) {

        Long userId = authUtil.getCurrentUserId();

        Project project = getAccessibleProjectById(projectId, userId);

        long ownerCount = projectMemberRepository
                .countByIdProjectIdAndProjectRole(projectId, ProjectRole.OWNER);

        if(ownerCount == 1){
            throw new BadRequestException("Cannot delete the project with only one owner.");
        }

        project.setDeletedAt(Instant.now());

        projectRepository.save(project);
    }

    @Override
    public boolean hasPermission(
            Long projectId,
            ProjectPermission permission
    ) {
        return securityExpressions.hasPermission(
                projectId,
                permission
        );
    }

    private Project getAccessibleProjectById(
            Long projectId,
            Long userId
    ) {

        return projectRepository
                .findAccessibleProjectById(projectId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project",
                                projectId.toString()
                        )
                );
    }

    private ProjectRepository.ProjectWithRole getAccessibleProjectWithRole(
            Long projectId,
            Long userId
    ) {

        return projectRepository
                .findAccessibleProjectByIdWithRole(projectId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project",
                                projectId.toString()
                        )
                );
    }

    private boolean canCreateNewProject() {

        Long userId = authUtil.getCurrentUserId();

        if (userId == null) {
            return false;
        }

        PlanDto plan = accountClient.getCurrentSubscribedPlanByUser();

        int maxAllowed = plan.maxProjects();

        int ownedCount =
                projectMemberRepository.countProjectOwnedByUser(userId);

        return ownedCount < maxAllowed;
    }
}