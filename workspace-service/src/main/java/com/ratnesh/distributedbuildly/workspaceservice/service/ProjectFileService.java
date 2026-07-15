package com.ratnesh.distributedbuildly.workspaceservice.service;


import com.ratnesh.distributedbuildly.commonlib.dto.FileTreeDto;

public interface ProjectFileService {
    FileTreeDto getFileTree(Long projectId);

    String getFileContent(Long projectId, String path);

    void saveFile(Long projectId, String filePath, String fileContent);
}
