package com.declanhurneytransport.vehicle.controller;

import com.declanhurneytransport.vehicle.entity.Vehicle;
import com.declanhurneytransport.vehicle.entity.VehicleStatus;
import com.declanhurneytransport.vehicle.service.VehicleService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/vehicles")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public Page<Vehicle> findAll(
            @PageableDefault(size = 20, sort = "vehicleNumber")
            Pageable pageable
    ) {
        return vehicleService.findAll(pageable);
    }

    @GetMapping("/active")
    public Page<Vehicle> findActive(
            @PageableDefault(size = 20, sort = "vehicleNumber")
            Pageable pageable
    ) {
        return vehicleService.findActive(pageable);
    }

    @GetMapping("/inactive")
    public Page<Vehicle> findInactive(
            @PageableDefault(size = 20, sort = "vehicleNumber")
            Pageable pageable
    ) {
        return vehicleService.findInactive(pageable);
    }

    @GetMapping("/status/{status}")
    public Page<Vehicle> findByStatus(
            @PathVariable VehicleStatus status,
            @PageableDefault(size = 20, sort = "vehicleNumber")
            Pageable pageable
    ) {
        return vehicleService.findByStatus(status, pageable);
    }

    @GetMapping("/{id}")
    public Vehicle findById(@PathVariable UUID id) {
        return vehicleService.findById(id);
    }

    @GetMapping("/number/{vehicleNumber}")
    public Vehicle findByVehicleNumber(
            @PathVariable String vehicleNumber
    ) {
        return vehicleService.findByVehicleNumber(vehicleNumber);
    }

    @GetMapping("/registration/{registrationNumber}")
    public Vehicle findByRegistrationNumber(
            @PathVariable String registrationNumber
    ) {
        return vehicleService.findByRegistrationNumber(
                registrationNumber
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Vehicle create(@Valid @RequestBody Vehicle vehicle) {
        return vehicleService.create(vehicle);
    }

    @PutMapping("/{id}")
    public Vehicle update(
            @PathVariable UUID id,
            @Valid @RequestBody Vehicle vehicle
    ) {
        return vehicleService.update(id, vehicle);
    }

    @PatchMapping("/{id}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activate(@PathVariable UUID id) {
        vehicleService.activate(id);
    }

    @PatchMapping("/{id}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID id) {
        vehicleService.deactivate(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        vehicleService.delete(id);
    }
}
