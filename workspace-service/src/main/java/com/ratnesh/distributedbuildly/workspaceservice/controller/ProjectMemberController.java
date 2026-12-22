package com.ratnesh.distributedbuildly.workspaceservice.controller;


import com.ratnesh.distributedbuildly.commonlib.security.AuthUtil;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.InviteMemberRequest;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.MemberResponse;
import com.ratnesh.distributedbuildly.workspaceservice.dto.MemberResponse.UpdateMemberRoleRequest;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectMemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor

@RequestMapping("/projects/{projectId}/members")
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;
    private final AuthUtil authUtil;

    @GetMapping
    public ResponseEntity<List<MemberResponse>> getProjectMembers(@PathVariable Long projectId){
        return ResponseEntity.ok(projectMemberService.getProjectMembers(projectId));
    }

    @PostMapping
    public ResponseEntity<MemberResponse> inviteMember(
            @PathVariable Long projectId,
            @RequestBody @Valid InviteMemberRequest request)
    {
        return ResponseEntity.status(HttpStatus.CREATED).body(projectMemberService.inviteMember(projectId,request));
    }


    @PatchMapping("/{memberId}")
    public ResponseEntity<MemberResponse> updateMemberRole(
            @PathVariable Long projectId,
            @PathVariable Long memberId,
            @RequestBody @Valid UpdateMemberRoleRequest request
            ){
        return ResponseEntity.ok(projectMemberService.updateMemberRole(projectId,memberId,request));
    }


    @DeleteMapping("/{memberId}")
    public ResponseEntity<Void> removeProjectMember(
            @PathVariable Long projectId,
            @PathVariable Long memberId
    ){
        projectMemberService.removeProjectMember(projectId,memberId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/accept")
    public ResponseEntity<Void> acceptInvitation(
            @PathVariable Long projectId) {

        projectMemberService.acceptInvitation(projectId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/decline")
    public ResponseEntity<Void> declineInvitation(
            @PathVariable Long projectId) {

        projectMemberService.declineInvitation(projectId);
        return ResponseEntity.noContent().build();
    }
}
