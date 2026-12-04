package com.declanhurneytransport.location.controller;

import com.declanhurneytransport.location.entity.Location;
import com.declanhurneytransport.location.service.LocationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/locations")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping
    public Page<Location> findAll(
            @PageableDefault(size = 20) Pageable pageable) {
        return locationService.findAll(pageable);
    }

    @GetMapping("/{id}")
    public Location findById(@PathVariable UUID id) {
        return locationService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Location create(@Valid @RequestBody Location location) {
        return locationService.create(location);
    }

    @PutMapping("/{id}")
    public Location update(
            @PathVariable UUID id,
            @Valid @RequestBody Location location) {
        return locationService.update(id, location);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        locationService.delete(id);
    }
}