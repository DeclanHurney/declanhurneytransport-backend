package com.declanhurneytransport.vehicle.service;

import com.declanhurneytransport.vehicle.entity.Vehicle;
import com.declanhurneytransport.vehicle.entity.VehicleStatus;
import com.declanhurneytransport.vehicle.repository.VehicleRepository;
import com.declanhurneytransport.vehicletype.entity.VehicleType;
import com.declanhurneytransport.vehicletype.repository.VehicleTypeRepository;

import jakarta.validation.Valid;
import jakarta.validation.Validator;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Validated
@Transactional(readOnly = true)
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleTypeRepository vehicleTypeRepository;
    private final Validator validator;

    public VehicleService(
            VehicleRepository vehicleRepository,
            VehicleTypeRepository vehicleTypeRepository,
            Validator validator
    ) {
        this.vehicleRepository = vehicleRepository;
        this.vehicleTypeRepository = vehicleTypeRepository;
        this.validator = validator;
    }

    public Page<Vehicle> findAll(Pageable pageable) {
        return vehicleRepository.findAll(pageable);
    }

    public Page<Vehicle> findActive(Pageable pageable) {
        return vehicleRepository.findByActiveTrue(pageable);
    }

    public Page<Vehicle> findInactive(Pageable pageable) {
        return vehicleRepository.findByActiveFalse(pageable);
    }

    public Page<Vehicle> findByStatus(
            VehicleStatus status,
            Pageable pageable
    ) {
        return vehicleRepository.findByStatus(status, pageable);
    }

    public Vehicle findById(UUID id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicle not found: " + id
                ));
    }

    public Vehicle findByVehicleNumber(String vehicleNumber) {
        return vehicleRepository.findByVehicleNumber(vehicleNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicle not found: " + vehicleNumber
                ));
    }

    public Vehicle findByRegistrationNumber(String registrationNumber) {
        return vehicleRepository.findByRegistrationNumber(registrationNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Vehicle not found with registration: "
                                + registrationNumber
                ));
    }

    @Transactional
    public Vehicle create(@Valid Vehicle vehicle) {

        vehicle.setVehicleType(resolveVehicleType(
                vehicle.getVehicleType().getId()
        ));

        validateVehicle(vehicle);

        ensureUniqueVehicleNumber(vehicle.getVehicleNumber(), null);
        ensureUniqueRegistrationNumber(
                vehicle.getRegistrationNumber(), null
        );
        ensureUniqueVin(vehicle.getVin(), null);

        return vehicleRepository.save(vehicle);
    }

    @Transactional
    public Vehicle update(UUID id, @Valid Vehicle updatedVehicle) {

        Vehicle existing = findById(id);

        UUID vehicleTypeId = updatedVehicle.getVehicleType() == null
                ? null
                : updatedVehicle.getVehicleType().getId();

        if (vehicleTypeId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle type is required"
            );
        }

        VehicleType vehicleType = resolveVehicleType(vehicleTypeId);

        ensureUniqueVehicleNumber(
                updatedVehicle.getVehicleNumber(), id
        );

        ensureUniqueRegistrationNumber(
                updatedVehicle.getRegistrationNumber(), id
        );

        ensureUniqueVin(updatedVehicle.getVin(), id);

        existing.setVehicleNumber(updatedVehicle.getVehicleNumber());
        existing.setRegistrationNumber(
                updatedVehicle.getRegistrationNumber()
        );
        existing.setVehicleType(vehicleType);
        existing.setMake(updatedVehicle.getMake());
        existing.setModel(updatedVehicle.getModel());
        existing.setYear(updatedVehicle.getYear());
        existing.setColour(updatedVehicle.getColour());
        existing.setVin(updatedVehicle.getVin());
        existing.setPassengerCapacity(
                updatedVehicle.getPassengerCapacity()
        );
        existing.setLuggageCapacity(
                updatedVehicle.getLuggageCapacity()
        );
        existing.setWheelchairAccessible(
                updatedVehicle.getWheelchairAccessible()
        );
        existing.setStatus(updatedVehicle.getStatus());
        existing.setCurrentMileage(updatedVehicle.getCurrentMileage());
        existing.setLastServiceDate(updatedVehicle.getLastServiceDate());
        existing.setNextServiceDate(updatedVehicle.getNextServiceDate());
        existing.setInsuranceExpiryDate(
                updatedVehicle.getInsuranceExpiryDate()
        );
        existing.setInspectionExpiryDate(
                updatedVehicle.getInspectionExpiryDate()
        );
        existing.setActive(updatedVehicle.getActive());
        existing.setNotes(updatedVehicle.getNotes());

        validateVehicle(existing);

        return vehicleRepository.save(existing);
    }

    @Transactional
    public void deactivate(UUID id) {
        Vehicle vehicle = findById(id);
        vehicle.setActive(false);
        vehicleRepository.save(vehicle);
    }

    @Transactional
    public void activate(UUID id) {
        Vehicle vehicle = findById(id);
        vehicle.setActive(true);
        vehicleRepository.save(vehicle);
    }

    @Transactional
    public void delete(UUID id) {
        Vehicle vehicle = findById(id);
        vehicleRepository.delete(vehicle);
    }

    private VehicleType resolveVehicleType(UUID vehicleTypeId) {
        if (vehicleTypeId == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Vehicle type is required"
            );
        }

        return vehicleTypeRepository.findById(vehicleTypeId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Vehicle type not found: " + vehicleTypeId
                ));
    }

    private void ensureUniqueVehicleNumber(
            String vehicleNumber,
            UUID currentId
    ) {
        vehicleRepository.findByVehicleNumber(vehicleNumber)
                .filter(vehicle -> !vehicle.getId().equals(currentId))
                .ifPresent(vehicle -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Vehicle number already exists: " + vehicleNumber
                    );
                });
    }

    private void ensureUniqueRegistrationNumber(
            String registrationNumber,
            UUID currentId
    ) {
        vehicleRepository.findByRegistrationNumber(registrationNumber)
                .filter(vehicle -> !vehicle.getId().equals(currentId))
                .ifPresent(vehicle -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "Registration number already exists: "
                                    + registrationNumber
                    );
                });
    }

    private void ensureUniqueVin(String vin, UUID currentId) {
        if (vin == null || vin.isBlank()) {
            return;
        }

        vehicleRepository.findByVin(vin)
                .filter(vehicle -> !vehicle.getId().equals(currentId))
                .ifPresent(vehicle -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT,
                            "VIN already exists: " + vin
                    );
                });
    }

    private void validateVehicle(Vehicle vehicle) {
        var violations = validator.validate(vehicle);

        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(v -> v.getPropertyPath() + ": "
                            + v.getMessage())
                    .sorted()
                    .reduce((a, b) -> a + "; " + b)
                    .orElse("Vehicle validation failed");

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    message
            );
        }

        BigDecimal mileage = vehicle.getCurrentMileage();

        if (mileage != null && mileage.signum() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current mileage cannot be negative"
            );
        }

        if (vehicle.getLastServiceDate() != null
                && vehicle.getNextServiceDate() != null
                && vehicle.getNextServiceDate()
                    .isBefore(vehicle.getLastServiceDate())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Next service date cannot be before last service date"
            );
        }
    }
}