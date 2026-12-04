package com.declanhurneytransport.address.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AddressResponse(

        UUID id,

        String addressLine1,

        String addressLine2,

        String city,

        String town,

        String county,

        String eircode,

        String stateProvince,

        String postalCode,

        String countryCode,

        BigDecimal latitude,

        BigDecimal longitude

) {}