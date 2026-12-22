package com.ratnesh.distributedbuildly.account_service.dto.Subscription;

import com.ratnesh.distributedbuildly.commonlib.dto.PlanDto;

import java.time.Instant;

public record SubscriptionResponse(
        PlanDto plan,
        String status,
        Instant currentPeriodEnd,
        Long tokenUsedToday,
        Long tokenUsedThisCycle
) {
}
