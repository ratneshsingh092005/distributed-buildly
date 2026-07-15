package com.ratnesh.distributedbuildly.account_service.mapper;

import com.ratnesh.distributedbuildly.account_service.dto.Subscription.SubscriptionResponse;
import com.ratnesh.distributedbuildly.account_service.entity.Plan;
import com.ratnesh.distributedbuildly.account_service.entity.Subscription;
import com.ratnesh.distributedbuildly.commonlib.dto.PlanDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {
    SubscriptionResponse toSubscriptionResponse(Subscription subscription);

    PlanDto toPlanResponse(Plan plan);
}
