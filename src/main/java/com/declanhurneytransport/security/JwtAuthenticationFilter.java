package com.declanhurneytransport.security;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.declanhurneytransport.authentication.service.JwtService;
import com.declanhurneytransport.user.entity.TransportUser;
import com.declanhurneytransport.user.repository.TransportUserRepository;
import com.declanhurneytransport.userrole.entity.UserRole;
import com.declanhurneytransport.userrole.repository.UserRoleRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	
	private static final Logger logger =
	        LoggerFactory.getLogger(JwtAuthenticationFilter.class);
	

    private final JwtService jwtService;
    private final TransportUserRepository transportUserRepository;
    private final UserRoleRepository userRoleRepository;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            TransportUserRepository transportUserRepository,
            UserRoleRepository userRoleRepository) {

        this.jwtService = jwtService;
        this.transportUserRepository = transportUserRepository;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authorizationHeader =
                request.getHeader("Authorization");

        if (authorizationHeader == null ||
                !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token = authorizationHeader.substring(7);

        try {

            String username = jwtService.extractUsername(token);

            logger.info("JWT username extracted: {}", username);

            if (username != null &&
                    SecurityContextHolder.getContext()
                            .getAuthentication() == null) {

                boolean valid = jwtService.isTokenValid(token, username);

                logger.info("JWT token valid: {}", valid);

                if (valid) {

                    TransportUser transportUser =
                            transportUserRepository
                                    .findByUsername(username)
                                    .orElse(null);

                    logger.info("User found in database: {}",
                            transportUser != null);

                    if (transportUser != null) {

                        logger.info("User account active: {}",
                                transportUser.isActive());

                        if (transportUser.isActive()) {

//                            List<UserRole> userRoles =
//                                    userRoleRepository.findByUser_Id(
//                                            transportUser.getId()
//                                    );
                        	List<UserRole> userRoles =
                        	        userRoleRepository.findByUserIdWithRole(
                        	                transportUser.getId()
                        	        );

                            logger.info("Number of user roles: {}",
                                    userRoles.size());

                            var authorities = userRoles.stream()
                                    .map(userRole ->
                                        new SimpleGrantedAuthority(
                                            "ROLE_" +
                                            userRole.getRole().getCode()
                                        )
                                    )
                                    .toList();

                            User userDetails = new User(
                                    transportUser.getUsername(),
                                    transportUser.getPasswordHash(),
                                    authorities
                            );

                            UsernamePasswordAuthenticationToken authentication =
                                    new UsernamePasswordAuthenticationToken(
                                            userDetails,
                                            null,
                                            userDetails.getAuthorities()
                                    );

                            authentication.setDetails(
                                    new WebAuthenticationDetailsSource()
                                            .buildDetails(request)
                            );

                            SecurityContextHolder.getContext()
                                    .setAuthentication(authentication);

                            logger.info("JWT authentication successful");

                        }
                    }
                }
            }

        } catch (Exception exception) {

            logger.error("JWT authentication failed", exception);

            SecurityContextHolder.clearContext();

        }

        filterChain.doFilter(request, response);
    }
}