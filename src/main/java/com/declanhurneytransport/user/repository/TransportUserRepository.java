package com.declanhurneytransport.user.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.declanhurneytransport.user.entity.TransportUser;

public interface TransportUserRepository
extends JpaRepository<TransportUser, UUID> {

Optional<TransportUser> findByUsername(String username);
Optional<TransportUser> findByEmail(String email);
boolean existsByUsername(String username);
boolean existsByEmail(String email);

}