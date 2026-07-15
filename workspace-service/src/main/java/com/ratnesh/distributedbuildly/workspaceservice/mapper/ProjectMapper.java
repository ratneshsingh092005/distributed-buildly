package com.ratnesh.distributedbuildly.workspaceservice.mapper;

import com.ratnesh.distributedbuildly.commonlib.enums.ProjectRole;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.ProjectSummaryResponse;
import com.ratnesh.distributedbuildly.workspaceservice.entity.Project;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectMapper {

    ProjectResponse toProjectResponse(Project project);
//    @Mapping(target = "role", source = "projectRole")
    ProjectSummaryResponse toProjectSummaryResponse(Project project, ProjectRole role);

    List<ProjectSummaryResponse> toListOfProjectSummaryResponse(List<Project> projects );

}
