package com.ratnesh.distributedbuildly.commonlib.dto;

public record PlanDto(
        Long id,
        String name,
        Integer maxProjects,
        Integer maxTokensPerDay,
        Boolean unlimitedAi,
        Long price,
        String currency

) {
}
