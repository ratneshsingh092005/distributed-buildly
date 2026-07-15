package com.ratnesh.distributedbuildly.workspaceservice.service.impl;


import com.ratnesh.distributedbuildly.commonlib.dto.UserDto;
import com.ratnesh.distributedbuildly.commonlib.error.ResourceNotFoundException;
import com.ratnesh.distributedbuildly.commonlib.security.AuthUtil;
import com.ratnesh.distributedbuildly.workspaceservice.client.AccountClient;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.InviteMemberRequest;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.MemberResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.UpdateMemberRoleRequest;
import com.ratnesh.distributedbuildly.workspaceservice.entity.Project;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMember;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMemberId;
import com.ratnesh.distributedbuildly.workspaceservice.mapper.ProjectMemberMapper;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectMemberRepository;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectRepository;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectMemberService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class ProjectMemberServiceImpl implements ProjectMemberService {

    ProjectMemberRepository projectMemberRepository;
    ProjectRepository projectRepository;
    ProjectMemberMapper projectMemberMapper;
    AuthUtil authUtil;
    AccountClient accountClient;

    @Override
    @PreAuthorize("@security.canViewMembers(#projectId)")
    public List<MemberResponse> getProjectMembers(Long projectId) {

        Long userId = authUtil.getCurrentUserId();
        Project project = getAccessibleProjectById(projectId,userId);

        return
                projectMemberRepository.findByIdProjectId(projectId)
                .stream()
                .map(projectMemberMapper::toProjectMemberResponseFromMember)
                .toList();



    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")

    public MemberResponse inviteMember(Long projectId, InviteMemberRequest request) {
        Long userId = authUtil.getCurrentUserId();

        Project project = getAccessibleProjectById(projectId,userId);

        UserDto invitee = accountClient.getUserByEmail(request.username()).orElseThrow(
                ()-> new ResourceNotFoundException("User",request.username())
        );
        if(invitee.id().equals(userId)){
            throw  new RuntimeException("Cannot invite yourself");
        }

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId,invitee.id()) ;

        if(projectMemberRepository.existsById(projectMemberId)){
            throw new RuntimeException("Cannot invite once again");
        }

        ProjectMember projectMember = ProjectMember.builder()
                .id(projectMemberId)
                .project(project)
                .projectRole(request.role())
                .invitedAt(Instant.now())
                .build();

        projectMemberRepository.save(projectMember);
        return projectMemberMapper.toProjectMemberResponseFromMember(projectMember);
    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")

    public MemberResponse updateMemberRole(Long projectId, Long memberId, UpdateMemberRoleRequest request) {

        Long userId = authUtil.getCurrentUserId();

        Project project = getAccessibleProjectById(projectId,userId);

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId,memberId) ;
        ProjectMember projectMember = projectMemberRepository.findById(projectMemberId).orElseThrow();

        projectMember.setProjectRole(request.role());

        projectMemberRepository.save(projectMember);

        return projectMemberMapper.toProjectMemberResponseFromMember(projectMember);
    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")

    public void removeProjectMember(Long projectId, Long memberId) {
        Long userId = authUtil.getCurrentUserId();

        Project project = getAccessibleProjectById(projectId,userId);

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId,memberId) ;
        if (!projectMemberRepository.existsById(projectMemberId)){
            throw new RuntimeException("Member not found in project");
        }
        projectMemberRepository.deleteById(projectMemberId);
    }


    public Project getAccessibleProjectById(Long projectId, Long userId) {
        return projectRepository.findAccessibleProjectById(projectId, userId).orElseThrow();
    }

}