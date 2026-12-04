package com.declanhurneytransport.address.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.declanhurneytransport.address.entity.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address, UUID> {

}