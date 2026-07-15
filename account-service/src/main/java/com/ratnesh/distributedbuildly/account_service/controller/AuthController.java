 package com.ratnesh.distributedbuildly.account_service.controller;

import com.ratnesh.distributedbuildly.account_service.dto.auth.AuthResponse;
import com.ratnesh.distributedbuildly.account_service.dto.auth.LoginRequest;
import com.ratnesh.distributedbuildly.account_service.dto.auth.SignupRequest;
import com.ratnesh.distributedbuildly.account_service.dto.auth.UserProfileResponse;
import com.ratnesh.distributedbuildly.account_service.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

 @RestController
 @RequiredArgsConstructor

 @RequestMapping("/auth")

 public class AuthController {
//    UserService userService;

     private final AuthService authService;
     @PostMapping("/signup")
     public ResponseEntity<AuthResponse> signup(@RequestBody @Valid SignupRequest request){
         return ResponseEntity.ok(authService.signup(request));
     }

     @PostMapping("/login")
     public ResponseEntity<AuthResponse> login(@RequestBody @Valid LoginRequest request){
         return ResponseEntity.ok(authService.login(request));
     }

   //     @GetMapping("/me")
    //      public ResponseEntity<UserProfileResponse> getProfile(){
    //         Long userId = 1L;
    //         return ResponseEntity.ok(userService.getProfile(userId));
    //         return null;
    //     } TODO
 }
