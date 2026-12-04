package com.declanhurneytransport.address.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressUpdateRequest(

        @NotBlank
        @Size(max = 255)
        String addressLine1,

        @Size(max = 255)
        String addressLine2,

        @Size(max = 100)
        String city,

        @Size(max = 100)
        String town,

        @Size(max = 100)
        String county,

        @Size(max = 20)
        String eircode,

        @Size(max = 100)
        String stateProvince,

        @Size(max = 20)
        String postalCode,

        @Pattern(regexp = "[A-Z]{2}")
        String countryCode

) {}
