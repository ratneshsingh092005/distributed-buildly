package com.ratnesh.distributedbuildly.workspaceservice.service.impl;


import com.ratnesh.distributedbuildly.commonlib.dto.FileNodeDto;
import com.ratnesh.distributedbuildly.commonlib.dto.FileTreeDto;
import com.ratnesh.distributedbuildly.commonlib.error.ResourceNotFoundException;
import com.ratnesh.distributedbuildly.workspaceservice.dto.project.FileContentResponse;

import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectFile;
import com.ratnesh.distributedbuildly.workspaceservice.entity.Project;

import com.ratnesh.distributedbuildly.workspaceservice.mapper.ProjectFileMapper;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectFileRepository;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectRepository;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectFileService;
import io.minio.GetObjectArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProjectFileServiceImpl implements ProjectFileService {

    private final ProjectFileRepository projectFileRepository;
    private final ProjectRepository projectRepository;
    private final MinioClient minioClient;
    private final ProjectFileMapper projectFileMapper;

    @Value("${minio.project-bucket}")
    private String projectBucket;



    @Override
    public FileTreeDto getFileTree(Long projectId) {
        List<ProjectFile> projectFileList = projectFileRepository.findByProjectId(projectId);
        List<FileNodeDto> projectFileNode =  projectFileMapper.toListOfFileNode(projectFileList);
        return new FileTreeDto(projectFileNode);

    }

    @Override
        public String getFileContent(Long projectId, String path) {
            ProjectFile file = projectFileRepository
                .findByProjectIdAndPath(projectId, path).orElseThrow(
                () -> new ResourceNotFoundException("ProjectFile", path));

            String objectName = file.getMinioObjectKey();
            try (
                    InputStream is = minioClient.getObject(
                            GetObjectArgs.builder()
                                    .bucket(projectBucket)
                                    .object(objectName)
                                    .build())) {

                String content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                return content;
            } catch (Exception e) {
                log.error("Failed to read file: {}/{}", projectId, path, e);
                throw new RuntimeException("Failed to read file content", e);
            }

    }

    @Override
    @Transactional
    public void saveFile(Long projectId, String filePath, String fileContent) {

        //save metadata in PostgreSQL
        //save content in minio

        Project project = projectRepository.findById(projectId).orElseThrow(
                () -> new ResourceNotFoundException("Project", projectId.toString())
        );

        //we don't want path to start with '/'
        String cleanPath = filePath.startsWith("/") ? filePath.substring(1) : filePath;
        String objectKey = projectId + "/" + cleanPath;

        try {
            byte[] contentBytes = fileContent.getBytes(StandardCharsets.UTF_8);
            InputStream inputStream = new ByteArrayInputStream(contentBytes);
            // saving the file content
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(projectBucket)
                            .object(objectKey)
                            .stream(inputStream, contentBytes.length, -1)
                            .contentType(determineContentType(filePath))
                            .build());

            // Saving the metaData
            ProjectFile file = projectFileRepository.findByProjectIdAndPath(projectId, cleanPath)
                    .orElseGet(() -> ProjectFile.builder()
                            .project(project)
                            .path(cleanPath)
                            .minioObjectKey(objectKey) // Use the key we generated
                            .createdAt(Instant.now())
                            .build());

            file.setUpdatedAt(Instant.now());
            projectFileRepository.save(file);
            log.info("Saved file: {}", objectKey);
        } catch (Exception e) {
            log.error("Failed to save file {}/{}", projectId, cleanPath, e);
            throw new RuntimeException("File save failed", e);
        }
    }

    private String determineContentType(String path) {
        String type = URLConnection.guessContentTypeFromName(path);
        if (type != null) return type;
        if (path.endsWith(".jsx") || path.endsWith(".ts") || path.endsWith(".tsx")) return "text/javascript";
        if (path.endsWith(".json")) return "application/json";
        if (path.endsWith(".css")) return "text/css";

        return "text/plain";
    }
}
