package com.ratnesh.distributedbuildly.intelligenceservice.client;

import com.ratnesh.distributedbuildly.commonlib.dto.PlanDto;
import com.ratnesh.distributedbuildly.commonlib.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@FeignClient(name = "account-service",path="/account",url="${ACCOUNT_SERVICE_URL:}")
public interface AccountClient {


    @GetMapping("/internal/v1/billing/current-plan")
    PlanDto getCurrentSubscribedPlanByUser();
}
