package com.ratnesh.distributedbuildly.workspaceservice.service;


import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.InviteMemberRequest;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.MemberResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.UpdateMemberRoleRequest;

import java.util.List;

public interface ProjectMemberService {
    List<MemberResponse> getProjectMembers(Long projectId);

    MemberResponse inviteMember(Long projectId, InviteMemberRequest request);

    MemberResponse updateMemberRole(Long projectId, Long memberId, UpdateMemberRoleRequest request);

    void removeProjectMember(Long projectId, Long memberId);

    void acceptInvitation(Long projectId);

    void declineInvitation(Long projectId);
}
