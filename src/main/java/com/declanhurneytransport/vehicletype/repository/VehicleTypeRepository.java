package com.declanhurneytransport.vehicletype.repository;

import com.declanhurneytransport.vehicletype.entity.VehicleType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VehicleTypeRepository
        extends JpaRepository<VehicleType, UUID> {
}