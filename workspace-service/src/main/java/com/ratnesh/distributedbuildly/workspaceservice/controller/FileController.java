package com.ratnesh.distributedbuildly.workspaceservice.controller;

import com.ratnesh.distributedbuildly.commonlib.dto.FileTreeDto;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.FileContentResponse;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/projects/{projectId}/files")
public class FileController {

    private final ProjectFileService fileService;

    @GetMapping
    public ResponseEntity<FileTreeDto> getFileTree(@PathVariable Long projectId){
        return ResponseEntity.ok(fileService.getFileTree(projectId));
    }


    @GetMapping("/content")
    public ResponseEntity<String> getFile(
            @PathVariable Long projectId,
            @RequestParam String path) {
        return ResponseEntity.ok(fileService.getFileContent(projectId, path));
    }
}
