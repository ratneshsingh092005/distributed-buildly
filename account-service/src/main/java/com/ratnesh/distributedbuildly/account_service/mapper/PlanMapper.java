package com.ratnesh.distributedbuildly.account_service.mapper;


import com.ratnesh.distributedbuildly.account_service.dto.Subscription.PlanResponse;
import com.ratnesh.distributedbuildly.account_service.entity.Plan;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PlanMapper {

    List<PlanResponse> toPlanResponse(List<Plan> plans);
}
