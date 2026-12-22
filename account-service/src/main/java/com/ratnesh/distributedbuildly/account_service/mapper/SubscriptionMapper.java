package com.ratnesh.distributedbuildly.account_service.mapper;

import com.ratnesh.distributedbuildly.account_service.dto.Subscription.PlanResponse;
import com.ratnesh.distributedbuildly.account_service.dto.Subscription.SubscriptionResponse;
import com.ratnesh.distributedbuildly.account_service.entity.Plan;
import com.ratnesh.distributedbuildly.account_service.entity.Subscription;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {
    SubscriptionResponse toSubscriptionResponse(Subscription subscription);


}
