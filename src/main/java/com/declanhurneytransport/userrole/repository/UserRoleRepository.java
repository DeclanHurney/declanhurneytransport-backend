package com.declanhurneytransport.userrole.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.declanhurneytransport.userrole.entity.UserRole;
import com.declanhurneytransport.userrole.entity.UserRoleId;

import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRoleRepository
extends JpaRepository<UserRole, UserRoleId> {

List<UserRole> findByUser_Id(UUID userId);
List<UserRole> findByRole_Id(UUID roleId);
boolean existsByUser_IdAndRole_Id(UUID userId, UUID roleId);
void deleteByUser_IdAndRole_Id(UUID userId, UUID roleId);
List<UserRole> findByUser_Username(String username);

@Query("""
	    SELECT ur
	    FROM UserRole ur
	    JOIN FETCH ur.role
	    WHERE ur.user.id = :userId
	    """)
	List<UserRole> findByUserIdWithRole(@Param("userId") UUID userId);

}