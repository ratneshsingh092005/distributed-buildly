package com.ratnesh.distributedbuildly.workspaceservice.mapper;


import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.MemberResponse;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMember;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProjectMemberMapper {

    @Mapping(target = "userId",source = "id.userId")
    MemberResponse toProjectMemberResponseFromMember(ProjectMember member);
}
