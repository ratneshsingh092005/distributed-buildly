package com.ratnesh.distributedbuildly.account_service.service;


import com.ratnesh.distributedbuildly.account_service.dto.Subscription.SubscriptionResponse;
import com.ratnesh.distributedbuildly.commonlib.dto.PlanDto;
import com.ratnesh.distributedbuildly.commonlib.enums.SubscriptionStatus;

import java.time.Instant;

public interface SubscriptionService {
    SubscriptionResponse getMySubscription();


    void activateSubscription(Long userId, Long planId, String gatewaySubscriptionId, String customerId);

    void updateSubscription(String gatewaySubscriptionId, SubscriptionStatus status, Instant periodStart, Instant periodEnd, Boolean cancelAtPeriodEnd, Long planId);

    void cancelSubscription(String gatewaySubscriptionId);

    void renewSubscriptionPeriod(String gatewaySubscriptionId, Instant periodStart, Instant periodEnd);

    void markSubscriptionPastDue(String gatewaySubscriptionId);

    PlanDto getCurrentSubscribedPlanByUser();
}
