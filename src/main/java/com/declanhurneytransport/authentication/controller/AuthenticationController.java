package com.declanhurneytransport.authentication.controller;


import com.declanhurneytransport.authentication.dto.LoginRequest;
import com.declanhurneytransport.authentication.dto.LoginResponse;
import com.declanhurneytransport.authentication.dto.RegisterRequest;
import com.declanhurneytransport.authentication.dto.RegisterResponse;
import com.declanhurneytransport.authentication.service.AuthenticationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    public AuthenticationController(
            AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        RegisterResponse response = authenticationService.register(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @Valid @RequestBody LoginRequest request) {

        LoginResponse response = authenticationService.login(request);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/test")
    public ResponseEntity<String> testAuthentication() {

        return ResponseEntity.ok(
                "JWT authentication successful! You are authenticated."
        );
    }
}