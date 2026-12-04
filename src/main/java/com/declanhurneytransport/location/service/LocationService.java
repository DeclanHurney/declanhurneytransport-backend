package com.declanhurneytransport.location.service;

import com.declanhurneytransport.location.entity.Location;
import com.declanhurneytransport.location.repository.LocationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LocationService {

    private final LocationRepository locationRepository;

    public LocationService(LocationRepository locationRepository) {
        this.locationRepository = locationRepository;
    }

    public Page<Location> findAll(Pageable pageable) {
        return locationRepository.findAll(pageable);
    }

    public Location findById(UUID id) {
        return locationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Location not found: " + id));
    }

    @Transactional
    public Location create(Location location) {
        location.onCreate();
        return locationRepository.save(location);
    }

    @Transactional
    public Location update(UUID id, Location updatedLocation) {
        Location existing = findById(id);

        // Copy the explicitly permitted fields from updatedLocation.
        // Implement using the actual Location entity's fields.

        return locationRepository.save(existing);
    }

    @Transactional
    public void delete(UUID id) {
        locationRepository.delete(findById(id));
    }
}
