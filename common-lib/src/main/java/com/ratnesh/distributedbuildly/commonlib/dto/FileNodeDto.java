package com.ratnesh.distributedbuildly.commonlib.dto;

public record FileNodeDto(
        String path
) {

    @Override
    public String toString() {
        return path;
    }
}
