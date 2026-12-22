package com.ratnesh.distributedbuildly.workspaceservice.service;


import com.ratnesh.distributedbuildly.commonlib.enums.ProjectPermission;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectRequest;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectSummaryResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectUpdateRequest;

import java.util.List;

public interface ProjectService {
    List<ProjectSummaryResponse> getUserProjects();

    ProjectSummaryResponse getUserProjectById( Long id);

    ProjectResponse createProject(ProjectRequest request);

    ProjectResponse updateProject(Long id, ProjectUpdateRequest request);

    void softDelete(Long id);

    boolean hasPermission(Long projectId, ProjectPermission permission);
}
