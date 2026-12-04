package com.declanhurneytransport.authentication.dto;

import java.util.UUID;

public record RegisterResponse(
        UUID id,
        String username,
        String email,
        String firstName,
        String lastName,
        String role
) {}
