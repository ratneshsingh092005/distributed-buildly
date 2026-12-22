
package com.ratnesh.distributedbuildly.account_service.service.impl;

import com.ratnesh.distributedbuildly.account_service.dto.Subscription.SubscriptionResponse;
import com.ratnesh.distributedbuildly.account_service.entity.Plan;
import com.ratnesh.distributedbuildly.account_service.entity.Subscription;
import com.ratnesh.distributedbuildly.account_service.entity.User;
import com.ratnesh.distributedbuildly.account_service.mapper.SubscriptionMapper;
import com.ratnesh.distributedbuildly.account_service.repository.PlanRepository;
import com.ratnesh.distributedbuildly.account_service.repository.SubscriptionRepository;
import com.ratnesh.distributedbuildly.account_service.repository.UserRepository;
import com.ratnesh.distributedbuildly.account_service.service.SubscriptionService;
import com.ratnesh.distributedbuildly.commonlib.dto.PlanDto;
import com.ratnesh.distributedbuildly.commonlib.enums.SubscriptionStatus;
import com.ratnesh.distributedbuildly.commonlib.error.ResourceNotFoundException;
import com.ratnesh.distributedbuildly.commonlib.security.AuthUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionServiceImpl implements SubscriptionService {

    private final AuthUtil authUtil;
    private final SubscriptionRepository subscriptionRepository;
    private final SubscriptionMapper subscriptionMapper;
    private final UserRepository userRepository;
    private final PlanRepository planRepository;

    @Override
    public SubscriptionResponse getMySubscription() {

        Long userId = authUtil.getCurrentUserId();

        Subscription currentSubscription =
                subscriptionRepository.findByUserIdAndStatusIn(
                        userId,
                        Set.of(
                                SubscriptionStatus.ACTIVE,
                                SubscriptionStatus.PAST_DUE,
                                SubscriptionStatus.TRIALING
                        )
                ).orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Subscription",
                                userId.toString()
                        )
                );

        return subscriptionMapper.toSubscriptionResponse(currentSubscription);
    }

    @Override
    public void activateSubscription(
            Long userId,
            Long planId,
            String gatewaySubscriptionId
    ) {

        boolean exists = subscriptionRepository
                .existsByStripeSubscriptionId(gatewaySubscriptionId);

        if (exists) {
            return;
        }

        User user = getUser(userId);
        Plan plan = getPlan(planId);

        Subscription subscription = Subscription.builder()
                .user(user)
                .plan(plan)
                .stripeSubscriptionId(gatewaySubscriptionId)
                .status(SubscriptionStatus.INCOMPLETE)
                .build();

        subscriptionRepository.save(subscription);
    }

    @Override
    @Transactional
    public void updateSubscription(
            String gatewaySubscriptionId,
            SubscriptionStatus status,
            Instant periodStart,
            Instant periodEnd,
            Boolean cancelAtPeriodEnd,
            Long planId
    ) {

        Subscription subscription = getSubscription(gatewaySubscriptionId);

        boolean hasSubscriptionUpdated = false;

        if (status != null && status != subscription.getStatus()) {
            subscription.setStatus(status);
            hasSubscriptionUpdated = true;
        }

        if (periodStart != null &&
                !periodStart.equals(subscription.getCurrentPeriodStart())) {
            subscription.setCurrentPeriodStart(periodStart);
            hasSubscriptionUpdated = true;
        }

        if (periodEnd != null &&
                !periodEnd.equals(subscription.getCurrentPeriodEnd())) {
            subscription.setCurrentPeriodEnd(periodEnd);
            hasSubscriptionUpdated = true;
        }

        if (cancelAtPeriodEnd != null &&
                !cancelAtPeriodEnd.equals(subscription.getCancelAtPeriodEnd())) {
            subscription.setCancelAtPeriodEnd(cancelAtPeriodEnd);
            hasSubscriptionUpdated = true;
        }

        if (planId != null &&
                !planId.equals(subscription.getPlan().getId())) {

            Plan newPlan = getPlan(planId);
            subscription.setPlan(newPlan);
            hasSubscriptionUpdated = true;
        }

        if (hasSubscriptionUpdated) {
            log.debug(
                    "Subscription has been updated: {}",
                    gatewaySubscriptionId
            );

            subscriptionRepository.save(subscription);
        }
    }

    @Override
    public void cancelSubscription(String gatewaySubscriptionId) {

        Subscription subscription = getSubscription(gatewaySubscriptionId);

        subscription.setStatus(SubscriptionStatus.CANCELLED);

        subscriptionRepository.save(subscription);
    }

    @Override
    public void renewSubscriptionPeriod(
            String gatewaySubscriptionId,
            Instant periodStart,
            Instant periodEnd
    ) {

        Subscription subscription = getSubscription(gatewaySubscriptionId);

        Instant newStart = periodStart != null
                ? periodStart
                : subscription.getCurrentPeriodEnd();

        subscription.setCurrentPeriodStart(newStart);
        subscription.setCurrentPeriodEnd(periodEnd);

        if (subscription.getStatus() == SubscriptionStatus.PAST_DUE ||
                subscription.getStatus() == SubscriptionStatus.INCOMPLETE) {
            subscription.setStatus(SubscriptionStatus.ACTIVE);
        }

        subscriptionRepository.save(subscription);
    }

    @Override
    public void markSubscriptionPastDue(String gatewaySubscriptionId) {

        Subscription subscription = getSubscription(gatewaySubscriptionId);

        if (subscription.getStatus() == SubscriptionStatus.PAST_DUE) {
            log.debug(
                    "Subscription is already past due, gatewaySubscriptionId: {}",
                    gatewaySubscriptionId
            );
            return;
        }

        subscription.setStatus(SubscriptionStatus.PAST_DUE);

        subscriptionRepository.save(subscription);

        // Notify user via email.
    }

    @Override
    public PlanDto getCurrentSubscribedPlanByUser() {

        Long userId = authUtil.getCurrentUserId();

        var currentSubscription =
                subscriptionRepository.findByUserIdAndStatusIn(
                        userId,
                        Set.of(
                                SubscriptionStatus.ACTIVE,
                                SubscriptionStatus.PAST_DUE,
                                SubscriptionStatus.TRIALING
                        )
                );

        if (currentSubscription.isPresent()) {
            return subscriptionMapper.toSubscriptionResponse(
                    currentSubscription.get()
            ).plan();
        }

        Plan freePlan = planRepository.findByName("FREE")
                .orElseThrow(() ->
                        new ResourceNotFoundException("Plan", "FREE")
                );

        return new PlanDto(
                freePlan.getId(),
                freePlan.getName(),
                freePlan.getMaxProjects(),
                freePlan.getMaxTokensPerDay(),
                freePlan.getUnlimitedAi(),
                freePlan.getPrice(),
                freePlan.getCurrency()
        );
    }

    // Utility methods

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User",
                                userId.toString()
                        )
                );
    }

    private Plan getPlan(Long planId) {
        return planRepository.findById(planId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Plan",
                                planId.toString()
                        )
                );
    }

    private Subscription getSubscription(String gatewaySubscriptionId) {
        return subscriptionRepository.findByStripeSubscriptionId(
                gatewaySubscriptionId
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "Subscription",
                        gatewaySubscriptionId
                )
        );
    }
}
