package com.ratnesh.distributedbuildly.workspaceservice.service;


import com.ratnesh.distributedbuildly.workspaceservice.dto.deploy.DeployResponse;

public interface DeploymentService {

    DeployResponse deploy(Long projectId);
}
