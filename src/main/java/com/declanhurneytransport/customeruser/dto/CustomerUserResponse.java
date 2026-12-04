package com.declanhurneytransport.customeruser.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record CustomerUserResponse(

    UUID id,
    String username,
    String email,
    String firstName,
    String lastName,
    String status,
    LocalDateTime createdAt

) {}
