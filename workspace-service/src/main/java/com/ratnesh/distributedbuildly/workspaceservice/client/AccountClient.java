package com.ratnesh.distributedbuildly.workspaceservice.client;

import com.ratnesh.distributedbuildly.commonlib.dto.PlanDto;
import com.ratnesh.distributedbuildly.commonlib.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@FeignClient(name = "account-service",path="/account")
public interface AccountClient {

    @GetMapping("/internal/v1/billing/current-plan")
    PlanDto getCurrentSubscribedPlanByUser();

    @GetMapping("/internal/v1/users/{id}")
    UserDto getUserById(@PathVariable Long id);

}
