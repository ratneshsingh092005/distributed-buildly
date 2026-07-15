package com.ratnesh.distributedbuildly.account_service.service;


import com.ratnesh.distributedbuildly.account_service.dto.auth.AuthResponse;
import com.ratnesh.distributedbuildly.account_service.dto.auth.LoginRequest;
import com.ratnesh.distributedbuildly.account_service.dto.auth.SignupRequest;

public interface AuthService {
    AuthResponse signup(SignupRequest request);

    AuthResponse login(LoginRequest request);

}
