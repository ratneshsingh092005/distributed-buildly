
package com.ratnesh.distributedbuildly.account_service.service.impl;

import com.ratnesh.distributedbuildly.account_service.dto.Subscription.PlanResponse;
import com.ratnesh.distributedbuildly.account_service.entity.Plan;
import com.ratnesh.distributedbuildly.account_service.repository.PlanRepository;
import com.ratnesh.distributedbuildly.account_service.service.PlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PlanServiceImpl implements PlanService {

    private final PlanRepository planRepository;

    @Override
    public List<PlanResponse> getAllPlans() {

        List<Plan> plans = planRepository.findAll();

        return plans.stream()
                .map(plan -> new PlanResponse(
                        plan.getId(),
                        plan.getName(),
                        plan.getPrice(),
                        plan.getCurrency(),
                        plan.getMaxProjects(),
                        plan.getMaxTokensPerDay(),
                        plan.getUnlimitedAi(),
                        plan.getActive()
                ))
                .toList();
    }
}
