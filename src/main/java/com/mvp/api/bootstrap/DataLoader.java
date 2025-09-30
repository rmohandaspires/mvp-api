package com.mvp.api.bootstrap;

/*
*
* Seeder (cria roles e um admin padrão)
* */

import com.mvp.api.user.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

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
            var admin = User.builder()
                    .username("admin")
                    .email("admin@local")
                    .password(encoder.encode("admin123"))
                    .roles(Set.of(adminRole, userRole))
                    .enabled(true)
                    .build();
            userRepo.save(admin);
        }
    }
}
