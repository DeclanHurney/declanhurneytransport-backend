package com.declanhurneytransport.vehicle.repository;

import com.declanhurneytransport.vehicle.entity.Vehicle;
import com.declanhurneytransport.vehicle.entity.VehicleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, UUID> {

    Optional<Vehicle> findByVehicleNumber(String vehicleNumber);

    Optional<Vehicle> findByRegistrationNumber(String registrationNumber);

    Optional<Vehicle> findByVin(String vin);

    boolean existsByVehicleNumber(String vehicleNumber);

    boolean existsByRegistrationNumber(String registrationNumber);

    boolean existsByVin(String vin);

    Page<Vehicle> findByActiveTrue(Pageable pageable);

    Page<Vehicle> findByActiveFalse(Pageable pageable);

    Page<Vehicle> findByStatus(VehicleStatus status, Pageable pageable);

    Page<Vehicle> findByActiveTrueAndStatus(
            VehicleStatus status,
            Pageable pageable
    );

    List<Vehicle> findByVehicleType_Id(UUID vehicleTypeId);

    @Query("""
        SELECT v
        FROM Vehicle v
        WHERE v.active = true
          AND v.status = :status
          AND v.passengerCapacity >= :passengerCapacity
        ORDER BY v.vehicleNumber
        """)
    List<Vehicle> findAvailableVehiclesByPassengerCapacity(
            @Param("status") VehicleStatus status,
            @Param("passengerCapacity") Integer passengerCapacity
    );
}
