package com.stackly.ajss.config;

import com.stackly.ajss.entity.Role;
import com.stackly.ajss.entity.User;
import com.stackly.ajss.repository.RoleRepository;
import com.stackly.ajss.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {

        if(userRepository.count()==0){

            Role adminRole =
                    roleRepository.save(
                            Role.builder()
                                    .roleName("ROLE_ADMIN")
                                    .build());

            Role userRole =
                    roleRepository.save(
                            Role.builder()
                                    .roleName("ROLE_USER")
                                    .build());

            User admin =
                    User.builder()
                            .username("admin")
                            .password(
                                    encoder.encode("admin123"))
                            .tenantId("TENANT_1")
                            .roles(Set.of(adminRole))
                            .build();

            User user =
                    User.builder()
                            .username("user")
                            .password(
                                    encoder.encode("user123"))
                            .tenantId("TENANT_1")
                            .roles(Set.of(userRole))
                            .build();

            userRepository.save(admin);
            userRepository.save(user);
        }
    }
}
