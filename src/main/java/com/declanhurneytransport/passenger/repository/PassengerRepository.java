package com.declanhurneytransport.passenger.repository;

import com.declanhurneytransport.passenger.entity.Passenger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PassengerRepository extends JpaRepository<Passenger, UUID> {

    List<Passenger> findByFirstNameIgnoreCase(String firstName);

    List<Passenger> findByLastNameIgnoreCase(String lastName);

    List<Passenger> findByEmailIgnoreCase(String email);

    List<Passenger> findByLastNameIgnoreCaseAndFirstNameIgnoreCase(
        String lastName,
        String firstName
    );
}