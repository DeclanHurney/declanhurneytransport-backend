package com.declanhurneytransport.customer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerUpdateRequest(

        @NotBlank
        @Size(max = 255)
        String name,

        @Size(max = 255)
        String legalName,

        @Size(max = 100)
        String registrationNumber,

        @Size(max = 100)
        String taxNumber,

        @Email
        @Size(max = 255)
        String email,

        @Size(max = 50)
        String phone,

        String notes

) {
}