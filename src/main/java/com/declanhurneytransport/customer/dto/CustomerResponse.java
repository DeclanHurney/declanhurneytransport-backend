package com.declanhurneytransport.customer.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.declanhurneytransport.address.dto.AddressResponse;

public record CustomerResponse(

        UUID id,

        String customerNumber,

        String customerType,

        String name,

        String legalName,

        String registrationNumber,

        String taxNumber,

        String email,

        String phone,

        String status,

        String defaultCurrency,

        Integer paymentTerms,

        BigDecimal creditLimit,

        String notes,
        
        AddressResponse billingAddress,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
	
	
}