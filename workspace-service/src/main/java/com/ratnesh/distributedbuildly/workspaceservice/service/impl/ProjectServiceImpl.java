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
import com.ratnesh.distributedbuildly.workspaceservice.entity.Project;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMember;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMemberId;
import com.ratnesh.distributedbuildly.workspaceservice.mapper.ProjectMapper;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectMemberRepository;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectRepository;
import com.ratnesh.distributedbuildly.workspaceservice.security.SecurityExpressions;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectService;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectTemplateService;
import jakarta.transaction.Transactional;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(makeFinal = true,level = AccessLevel.PRIVATE)
@Transactional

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

//        return projectRepository.findAllProjectAccessibleByUser(userId)
//                .stream()
//                .map(projectMapper::toProjectSummaryResponse)
//                .collect(Collectors.toList());
        Long userId = authUtil.getCurrentUserId();
        List<ProjectRepository.ProjectWithRole> projectWithRole = projectRepository.findAllProjectAccessibleByUser(userId);
        return projectWithRole.stream()
                .map(projectWithRole1 ->
                    projectMapper.toProjectSummaryResponse(projectWithRole1.getProject(),projectWithRole1.getRole())
                )
                .toList();
    }

    @Override


    @PreAuthorize("@security.canViewProject(#projectId)")
    public ProjectSummaryResponse getUserProjectById( Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        ProjectRepository.ProjectWithRole projectWithRole = projectRepository.findAccessibleProjectByIdWithRole(projectId,userId).orElseThrow(()-> new BadRequestException("Project Not Found"));
        return projectMapper.toProjectSummaryResponse(projectWithRole.getProject(),projectWithRole.getRole());
    }

    @Override
    public ProjectResponse createProject(ProjectRequest request) {

        if(!canCreateNewProject()){
            throw new BadRequestException("User cannot create a new project with current plan, Upgrade plan now");
        }
        Long ownerUserId = authUtil.getCurrentUserId();
//        User owner = userRepository.findById(userId).orElseThrow(()-> new ResourceNotFoundException("User",userId.toString()));




        Project project = Project.builder()
                .name(request.name())
                .isPublic(false)
                .build();
        project = projectRepository.save(project);


        ProjectMemberId projectMemberId = new ProjectMemberId(project.getId(), ownerUserId);
        ProjectMember projectMember = ProjectMember.builder()
                .id(projectMemberId)
                .projectRole(ProjectRole.OWNER)
                .acceptedAt(Instant.now())
                .invitedAt(Instant.now())
                .project(project)
                .build();

        projectMemberRepository.save(projectMember);

        projectTemplateService.initializeProjectFromTemplate(project.getId());
        return projectMapper.toProjectResponse(project);
    }



    @Override
    @PreAuthorize("@security.canEditProject(#projectId)")
    public ProjectResponse updateProduct(Long projectId, ProjectRequest request) {
        Long userId = authUtil.getCurrentUserId();
        Project project = getAccessibleProjectById(projectId,userId);
        project.setName(request.name());
        project = projectRepository.save(project);
        return projectMapper.toProjectResponse(project);
    }

    @Override
    @PreAuthorize("@security.canDeleteProject(#projectId)")
    public void softDelete(Long projectId) {
        Long userId = authUtil.getCurrentUserId();
        Project project = getAccessibleProjectById(projectId,userId);

        project.setDeletedAt(Instant.now());
       projectRepository.save(project);
//no need of .save() though bz of dirty checking due to use of transactional
    }

    @Override
    public boolean hasPermission(Long projectId, ProjectPermission permission) {
        return securityExpressions.hasPermission(projectId, permission);

    }


    public Project getAccessibleProjectById(Long projectId,Long userId){
        return projectRepository.findAccessibleProjectById(projectId,userId)
                .orElseThrow(()->new ResourceNotFoundException("Project",projectId.toString()));
    }

    private boolean canCreateNewProject() {
        Long userId = authUtil.getCurrentUserId();
        if (userId == null) {
            return false;
        }
        PlanDto plan = accountClient.getCurrentSubscribedPlanByUser();

        int maxAllowed = plan.maxProjects();
        int ownedCount = projectMemberRepository.countProjectOwnedByUser(userId);

        return ownedCount < maxAllowed;
    }
}
