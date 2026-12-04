package com.declanhurneytransport.authentication.service;

import org.springframework.security.authentication.BadCredentialsException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.declanhurneytransport.authentication.dto.RegisterRequest;
import com.declanhurneytransport.authentication.dto.RegisterResponse;
import com.declanhurneytransport.authentication.dto.LoginRequest;
import com.declanhurneytransport.authentication.dto.LoginResponse;
import com.declanhurneytransport.role.entity.Role;
import com.declanhurneytransport.role.repository.RoleRepository;
import com.declanhurneytransport.user.entity.TransportUser;
import com.declanhurneytransport.user.repository.TransportUserRepository;
import com.declanhurneytransport.userrole.entity.UserRole;
import com.declanhurneytransport.userrole.repository.UserRoleRepository;

import java.util.UUID;

import com.declanhurneytransport.customer.entity.Customer;
import com.declanhurneytransport.customer.repository.CustomerRepository;
import com.declanhurneytransport.customeruser.entity.CustomerUser;
import com.declanhurneytransport.customeruser.repository.CustomerUserRepository;
import com.declanhurneytransport.customeruser.dto.CustomerUserCreateRequest;
import java.util.List;

import com.declanhurneytransport.customeruser.dto.CustomerUserResponse;

@Service
public class AuthenticationService {
	private static final Logger logger =
	        LoggerFactory.getLogger(AuthenticationService.class);

    private final TransportUserRepository transportUserRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final CustomerRepository customerRepository;
    private final CustomerUserRepository customerUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthenticationService(
            TransportUserRepository transportUserRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            CustomerRepository customerRepository,
            CustomerUserRepository customerUserRepository) {

        this.transportUserRepository = transportUserRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.customerRepository = customerRepository;
        this.customerUserRepository = customerUserRepository;
    }

    // CUSTOMER REGISTRATION

    @Transactional
    public RegisterResponse register(RegisterRequest request) {

        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        if (transportUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username is already registered");
        }

        if (transportUserRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        Role customerRole = roleRepository.findByCode("CUSTOMER")
                .orElseThrow(() -> new IllegalStateException(
                        "CUSTOMER role was not found in the database"));

        String encodedPassword =
                passwordEncoder.encode(request.password());

        TransportUser user = new TransportUser(
                username,
                email,
                encodedPassword,
                request.firstName().trim(),
                request.lastName().trim()
        );

        TransportUser savedUser =
                transportUserRepository.saveAndFlush(user);

        UserRole userRole = new UserRole(savedUser, customerRole);

        userRoleRepository.save(userRole);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                customerRole.getCode()
        );
    }
 // CREATE ADDITIONAL CUSTOMER USER

    @Transactional
    public RegisterResponse registerAdditionalCustomerUser(
            UUID customerId,
            CustomerUserCreateRequest request) {

        // Find the existing customer
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer was not found"));

        String username = request.username().trim();
        String email = request.email().trim().toLowerCase();

        // Check username uniqueness
        if (transportUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username is already registered");
        }

        // Check email uniqueness
        if (transportUserRepository.existsByEmail(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        // Retrieve CUSTOMER role
        Role customerRole = roleRepository.findByCode("CUSTOMER")
                .orElseThrow(() -> new IllegalStateException(
                        "CUSTOMER role was not found in the database"));

        // Encrypt password
        String encodedPassword =
                passwordEncoder.encode(request.password());

        // Create user
        TransportUser user = new TransportUser(
                username,
                email,
                encodedPassword,
                request.firstName().trim(),
                request.lastName().trim()
        );

        TransportUser savedUser =
                transportUserRepository.saveAndFlush(user);

        // Assign CUSTOMER role
        UserRole userRole = new UserRole(savedUser, customerRole);

        userRoleRepository.save(userRole);

        // Associate login account with existing customer
        CustomerUser customerUser =
                new CustomerUser(customer, savedUser);

        customerUserRepository.save(customerUser);

        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getEmail(),
                savedUser.getFirstName(),
                savedUser.getLastName(),
                customerRole.getCode()
        );
    }
    // RETRIEVE ALL USERS ASSOCIATED WITH A CUSTOMER

    @Transactional(readOnly = true)
    public List<CustomerUserResponse> getCustomerUsers(UUID customerId) {

        // Verify that the customer exists
        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException(
                    "Customer was not found");
        }

        // Retrieve all user associations for this customer
        return customerUserRepository.findByCustomer_Id(customerId)
                .stream()
                .map(customerUser -> {

                    TransportUser user = customerUser.getUser();

                    return new CustomerUserResponse(
                            user.getId(),
                            user.getUsername(),
                            user.getEmail(),
                            user.getFirstName(),
                            user.getLastName(),
                            user.getStatus().toString(),
                            user.getCreatedAt()
                    );
                })
                .toList();
    }

    // CUSTOMER LOGIN

    @Transactional
    public LoginResponse login(LoginRequest request) {

    	String identifier = request.usernameOrEmail().trim();

    	logger.info("Login attempt received");

    	TransportUser user = transportUserRepository
    	        .findByUsername(identifier)
    	        .or(() -> transportUserRepository.findByEmail(
    	                identifier.toLowerCase()))
    	        .orElse(null);

    	logger.info("User found: {}", user != null);

    	if (user == null) {
    	    throw new BadCredentialsException(
    	            "Invalid username/email or password");
    	}

    	boolean passwordMatches = passwordEncoder.matches(
    	        request.password(),
    	        user.getPasswordHash());

    	logger.info("Password matches: {}", passwordMatches);

    	logger.info("Account active: {}", user.isActive());

    	if (!passwordMatches || !user.isActive()) {
    	    throw new BadCredentialsException(
    	            "Invalid username/email or password");
    	}

        // Retrieve the user's assigned role
        UserRole userRole = userRoleRepository
                .findByUser_Id(user.getId())
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException(
                        "User has no assigned role"));

        String role = userRole.getRole().getCode();

        // Record successful login
        user.recordSuccessfulLogin();

        transportUserRepository.save(user);

        // Generate JWT
        String token = jwtService.generateToken(user, role);

        return new LoginResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                role,
                token,
                "Bearer"
        );
    }

}