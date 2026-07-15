package com.ratnesh.distributedbuildly.workspaceservice.entity;

import com.ratnesh.distributedbuildly.commonlib.enums.PreviewStatus;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

import java.time.Instant;

@Getter
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)

public class Preview {
    Long id;
    Project project;
    String nameSpace;
    String podName;
    String previewUrl;
    PreviewStatus status;
    Instant startedAT;
    Instant terminatedAt;
    Instant createdAt;
}
