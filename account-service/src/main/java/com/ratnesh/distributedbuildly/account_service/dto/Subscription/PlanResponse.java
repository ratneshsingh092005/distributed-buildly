package com.ratnesh.distributedbuildly.account_service.dto.Subscription;

public record PlanResponse(
        Long id,
        String name,
        Long price,
        String currency,
        Integer maxProjects,
        Integer maxTokensPerDay,
        Boolean unlimitedAi,
        Boolean active
) {
}