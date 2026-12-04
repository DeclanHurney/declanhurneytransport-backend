package com.declanhurneytransport.authentication.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.declanhurneytransport.user.entity.TransportUser;
import com.declanhurneytransport.user.repository.TransportUserRepository;
import com.declanhurneytransport.userrole.entity.UserRole;
import com.declanhurneytransport.userrole.repository.UserRoleRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

private final TransportUserRepository transportUserRepository;
private final UserRoleRepository userRoleRepository;
public CustomUserDetailsService(
        TransportUserRepository transportUserRepository,
        UserRoleRepository userRoleRepository) {
    this.transportUserRepository = transportUserRepository;
    this.userRoleRepository = userRoleRepository;
}
@Override
@Transactional(readOnly = true)
public UserDetails loadUserByUsername(String username)
        throws UsernameNotFoundException {
    // 1. Find user by username
    TransportUser transportUser = transportUserRepository
            .findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                    "User not found: " + username));
    // 2. Check whether user is active
    if (!transportUser.isActive()) {
        throw new UsernameNotFoundException(
                "User account is not active: " + username);
    }
    // 3. Retrieve user's assigned roles
    UUID userId = transportUser.getId();
    List<UserRole> userRoles = userRoleRepository
            .findByUser_Id(userId);
    // 4. Convert database roles into Spring Security authorities
    List<GrantedAuthority> authorities = userRoles.stream()
            .map(UserRole::getRole)
            .map(role -> new SimpleGrantedAuthority(
                    "ROLE_" + role.getCode().toUpperCase()))
            .map(GrantedAuthority.class::cast)
            .toList();
    // 5. Return Spring Security UserDetails
    return User.builder()
            .username(transportUser.getUsername())
            .password(transportUser.getPasswordHash())
            .authorities(authorities)
            .build();
}

}