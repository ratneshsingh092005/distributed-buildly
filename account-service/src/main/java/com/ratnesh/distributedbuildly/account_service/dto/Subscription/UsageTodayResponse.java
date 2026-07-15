package com.ratnesh.distributedbuildly.account_service.dto.Subscription;


public record UsageTodayResponse(
        Integer tokenUsed,
        Integer tokenLimit,
        Integer previewsRunning,
        Integer previewsLimit
) {
}
