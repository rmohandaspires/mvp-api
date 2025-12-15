package com.mvp.api.bootstrap;

import com.mvp.api.user.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final RoleRepository roleRepo;
    private final UserRepository userRepo;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        var adminRole = roleRepo.findByName(RoleName.ROLE_ADMIN).orElseGet(() ->
                roleRepo.save(Role.builder().name(RoleName.ROLE_ADMIN).build()));
        var userRole = roleRepo.findByName(RoleName.ROLE_USER).orElseGet(() ->
                roleRepo.save(Role.builder().name(RoleName.ROLE_USER).build()));

        if (!userRepo.existsByUsername("admin")) {
            String adminPassword = System.getenv("ADMIN_PASSWORD");
            if (adminPassword == null || adminPassword.trim().isEmpty()) {
                adminPassword = "admin123";
                log.warn("ADMIN_PASSWORD not set, using default password for development");
            }
            
            var admin = User.builder()
                    .username("admin")
                    .email("admin@local")
                    .password(encoder.encode(adminPassword))
                    .roles(Set.of(adminRole, userRole))
                    .enabled(true)
                    .build();
            userRepo.save(admin);
            log.info("Admin user created successfully");
        }
    }
}