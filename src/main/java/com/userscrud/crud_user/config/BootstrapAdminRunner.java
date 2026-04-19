package com.userscrud.crud_user.config;

import com.userscrud.crud_user.user.User;
import com.userscrud.crud_user.user.UserRepository;
import com.userscrud.crud_user.user.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BootstrapAdminRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final BootstrapAdminProperties bootstrapAdminProperties;

    @Override
    public void run(String... args) {
        userRepository.findByEmailIgnoreCase(bootstrapAdminProperties.email())
                .orElseGet(() -> userRepository.save(User.builder()
                        .name(bootstrapAdminProperties.name())
                        .email(bootstrapAdminProperties.email().toLowerCase())
                        .password(passwordEncoder.encode(bootstrapAdminProperties.password()))
                        .role(UserRole.ADMIN)
                        .campus(bootstrapAdminProperties.campus())
                        .build()));
    }
}
