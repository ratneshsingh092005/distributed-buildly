package com.ratnesh.distributedbuildly.workspaceservice.service.impl;


import com.ratnesh.distributedbuildly.commonlib.dto.UserDto;
import com.ratnesh.distributedbuildly.commonlib.error.BadRequestException;
import com.ratnesh.distributedbuildly.commonlib.error.ResourceNotFoundException;
import com.ratnesh.distributedbuildly.commonlib.security.AuthUtil;
import com.ratnesh.distributedbuildly.workspaceservice.client.AccountClient;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.InviteMemberRequest;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.MemberResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.UpdateMemberRoleRequest;
import com.ratnesh.distributedbuildly.workspaceservice.entity.Project;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMember;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectMemberId;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectMemberRepository;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectRepository;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectMemberService;
import jakarta.transaction.Transactional;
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
@Transactional
public class ProjectMemberServiceImpl implements ProjectMemberService {

    ProjectMemberRepository projectMemberRepository;
    ProjectRepository projectRepository;
    AuthUtil authUtil;
    AccountClient accountClient;

    @Override
    @PreAuthorize("@security.canViewMembers(#projectId)")
    public List<MemberResponse> getProjectMembers(Long projectId) {

        return
                projectMemberRepository.findByIdProjectId(projectId)
                        .stream()
                        .map(this::toMemberResponse)
                        .toList();

    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")

    public MemberResponse inviteMember(Long projectId, InviteMemberRequest request) {
        Long userId = authUtil.getCurrentUserId();

        Project project = getAccessibleProjectById(projectId,userId);


        if(request.userId().equals(userId)){
            throw  new BadRequestException("You cannot invite yourself.");

        }

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId,request.userId()) ;

        if(projectMemberRepository.existsById(projectMemberId)){
            throw new BadRequestException("User is already a member of this project.");
        }

        ProjectMember projectMember = ProjectMember.builder()
                .id(projectMemberId)
                .project(project)
                .projectRole(request.role())
                .invitedAt(Instant.now())
                .build();

        projectMemberRepository.save(projectMember);

        return toMemberResponse(projectMember);
    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")

    public MemberResponse updateMemberRole(Long projectId, Long memberId, UpdateMemberRoleRequest request) {

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId,memberId) ;
        ProjectMember projectMember = projectMemberRepository.findById(projectMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("Project Member", memberId.toString()));

        projectMember.setProjectRole(request.role());

        projectMemberRepository.save(projectMember);

        return toMemberResponse(projectMember);
    }

    @Override
    @PreAuthorize("@security.canManageMembers(#projectId)")

    public void removeProjectMember(Long projectId, Long memberId) {

        ProjectMemberId projectMemberId = new ProjectMemberId(projectId,memberId) ;
        ProjectMember projectMember = projectMemberRepository.findById(projectMemberId)
                .orElseThrow(() -> new ResourceNotFoundException("Project Member", memberId.toString()));

        projectMemberRepository.delete(projectMember);
    }

    @Override
    public void acceptInvitation(Long projectId) {

        Long userId = authUtil.getCurrentUserId();

        ProjectMemberId id = new ProjectMemberId(projectId, userId);

        ProjectMember member = projectMemberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", projectId.toString()));

        if (member.getAcceptedAt() != null) {
            throw new BadRequestException("Invitation already accepted.");
        }

        member.setAcceptedAt(Instant.now());

        projectMemberRepository.save(member);
    }

    @Override
    public void declineInvitation(Long projectId) {

        Long userId = authUtil.getCurrentUserId();

        ProjectMemberId id = new ProjectMemberId(projectId, userId);

        ProjectMember member = projectMemberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Invitation", projectId.toString()));

        if (member.getAcceptedAt() != null) {
            throw new BadRequestException("Invitation already accepted.");
        }

        projectMemberRepository.delete(member);
    }

    private MemberResponse toMemberResponse(ProjectMember member) {

        Long userId = member.getId().getUserId();

        UserDto user = accountClient.getUserById(userId);

        return new MemberResponse(
                userId,
                user.username(),
                user.name(),
                member.getProjectRole(),
                member.getInvitedAt()
        );
    }


    private Project getAccessibleProjectById(Long projectId, Long userId) {
        return projectRepository.findAccessibleProjectById(projectId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId.toString()));
    }

}