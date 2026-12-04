package com.declanhurneytransport.role.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.declanhurneytransport.role.entity.Role;

public interface RoleRepository extends JpaRepository<Role, UUID> {

Optional<Role> findByCode(String code);
boolean existsByCode(String code);

}