package com.ratnesh.distributedbuildly.workspaceservice.service.impl;


import com.ratnesh.distributedbuildly.commonlib.error.ResourceNotFoundException;
import com.ratnesh.distributedbuildly.workspaceservice.entity.Project;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectFile;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectFileRepository;
import com.ratnesh.distributedbuildly.workspaceservice.repository.ProjectRepository;
import com.ratnesh.distributedbuildly.workspaceservice.service.ProjectTemplateService;
import io.minio.*;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@Service
@Slf4j
public class ProjectTemplateServiceImpl implements ProjectTemplateService {

    private final MinioClient minioClient;
    private final ProjectFileRepository projectFileRepository;
    private final ProjectRepository projectRepository;

    private static final String TEMPLATE_BUCKET = "starter-projects";
    private static final String TARGET_BUCKET = "projects";
    private static final String TEMPLATE_NAME = "react-vite-tailwind-daisyui-starter";

    @Override
    public void initializeProjectFromTemplate(Long projectId) {

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Project", projectId.toString()));

        try {

            Iterable<Result<Item>> results = minioClient.listObjects(
                    ListObjectsArgs.builder()
                            .bucket(TEMPLATE_BUCKET)
                            .prefix(TEMPLATE_NAME + "/")
                            .recursive(true)
                            .build()
            );

            List<ProjectFile> filesToSave = new ArrayList<>();

            for (Result<Item> result : results) {

                Item item = result.get();
                String sourceKey = item.objectName();

                String cleanPath =
                        sourceKey.replaceFirst(TEMPLATE_NAME + "/", "");

                String destKey = projectId + "/" + cleanPath;

                minioClient.copyObject(
                        CopyObjectArgs.builder()
                                .bucket(TARGET_BUCKET)
                                .object(destKey)
                                .source(
                                        CopySource.builder()
                                                .bucket(TEMPLATE_BUCKET)
                                                .object(sourceKey)
                                                .build()
                                )
                                .build()
                );

                ProjectFile projectFile = ProjectFile.builder()
                        .project(project)
                        .path(cleanPath)
                        .minioObjectKey(destKey)
                        .createdAt(Instant.now())
                        .updatedAt(Instant.now())
                        .build();

                filesToSave.add(projectFile);
            }

            projectFileRepository.saveAll(filesToSave);

            log.info("Initialized template for project {}", projectId);

        } catch (Exception e) {

            log.error(
                    "Failed to initialize template for project {}",
                    projectId,
                    e
            );

            throw new RuntimeException(
                    "Failed to initialize project from template",
                    e
            );
        }
    }
}