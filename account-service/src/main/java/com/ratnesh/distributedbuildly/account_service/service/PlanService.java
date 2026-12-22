package com.ratnesh.distributedbuildly.account_service.service;


import com.ratnesh.distributedbuildly.account_service.dto.Subscription.PlanResponse;

import java.util.List;

public interface PlanService {
    List<PlanResponse> getAllPlans();
}
