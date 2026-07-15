package com.ratnesh.distributedbuildly.commonlib.dto;

import java.util.List;

public record FileTreeDto(
        List<FileNodeDto> files
) {
}
