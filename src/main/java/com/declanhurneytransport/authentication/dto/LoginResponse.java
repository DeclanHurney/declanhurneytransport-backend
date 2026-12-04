package com.declanhurneytransport.authentication.dto;
import java.util.UUID;
public record LoginResponse(
        UUID id,
        String username,
        String email,
        String firstName,
        String lastName,
        String role,
        String token,
        String tokenType
) {}