package com.declanhurneytransport.authentication;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.declanhurneytransport.role.entity.Role;
import com.declanhurneytransport.role.repository.RoleRepository;
import com.declanhurneytransport.user.entity.TransportUser;
import com.declanhurneytransport.user.repository.TransportUserRepository;
import com.declanhurneytransport.userrole.entity.UserRole;
import com.declanhurneytransport.userrole.repository.UserRoleRepository;

@Component
@ConditionalOnProperty(
    name = "app.bootstrap-admin.enabled",
    havingValue = "true"
)
public class AdminUserBootstrap implements ApplicationRunner {

    private final TransportUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin.username}")
    private String username;

    @Value("${app.bootstrap-admin.email}")
    private String email;

    @Value("${app.bootstrap-admin.password}")
    private String password;

    public AdminUserBootstrap(
            TransportUserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (userRepository.existsByUsername(username)
                || userRepository.existsByEmail(email)) {

            System.out.println(
                "Bootstrap administrator username or email already exists. "
                + "Skipping administrator creation."
            );

            return;
        }

        Role adminRole = roleRepository.findByCode("ADMIN")
                .orElseThrow(() -> new IllegalStateException(
                    "ADMIN role not found in database"
                ));

        TransportUser admin = new TransportUser(
            username,
            email,
            passwordEncoder.encode(password),
            "System",
            "Administrator"
        );

        TransportUser savedAdmin =
                userRepository.saveAndFlush(admin);

        UserRole userRole = new UserRole(savedAdmin, adminRole);

        userRoleRepository.save(userRole);

        System.out.println(
            "Initial ADMIN account created successfully."
        );
    }
}




//What has changed?
//
//Previously:
//
//* Administrator exists.
//* Exception is thrown.
//* Application startup can fail.
//
//Now:
//
//* Administrator exists.
//* A message is displayed.
//* Bootstrap exits normally.
//* Existing administrator remains untouched.
//
//This also makes the bootstrap safe to execute repeatedly.