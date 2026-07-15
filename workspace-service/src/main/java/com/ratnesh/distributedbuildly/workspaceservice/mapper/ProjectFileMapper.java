package com.ratnesh.distributedbuildly.workspaceservice.mapper;


import com.ratnesh.distributedbuildly.commonlib.dto.FileNodeDto;
import com.ratnesh.distributedbuildly.workspaceservice.entity.ProjectFile;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProjectFileMapper {
    List<FileNodeDto> toListOfFileNode(List<ProjectFile> projectFileList);
}
