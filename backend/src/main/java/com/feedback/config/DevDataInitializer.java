package com.feedback.config;

import com.feedback.entity.User;
import com.feedback.enums.Role;
import com.feedback.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
@RequiredArgsConstructor
public class DevDataInitializer implements CommandLineRunner {

    private static final String DEFAULT_PASSWORD = "password123";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        upsertUser("admin", "admin@school.edu", Role.ADMIN);
        upsertUser("teacher1", "teacher1@school.edu", Role.TEACHER);
        upsertUser("teacher2", "teacher2@school.edu", Role.TEACHER);
    }

    private void upsertUser(String username, String email, Role role) {
        String encodedPassword = passwordEncoder.encode(DEFAULT_PASSWORD);

        userRepository.findByUsername(username).ifPresentOrElse(existingUser -> {
            existingUser.setEmail(email);
            existingUser.setRole(role);
            existingUser.setPasswordHash(encodedPassword);
            userRepository.save(existingUser);
        }, () -> {
            User user = User.builder()
                    .username(username)
                    .email(email)
                    .role(role)
                    .passwordHash(encodedPassword)
                    .build();
            userRepository.save(user);
        });
    }
}
