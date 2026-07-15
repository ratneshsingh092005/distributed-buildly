package com.ratnesh.distributedbuildly.intelligenceservice.service;


public interface UsageService {
    void recordTokenUsage(Long userId, int actualTokens);
    void checkDailyTokensUsage();
}
