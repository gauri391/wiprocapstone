package com.campus.auth.config;

import com.campus.auth.entity.Role;
import com.campus.auth.entity.User;
import com.campus.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates a default admin account on first start: admin@campus.com / admin123 */
@Component
public class AdminSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@campus.com")) {
            userRepository.save(new User("Campus Admin", "admin@campus.com",
                    passwordEncoder.encode("admin123"), Role.ADMIN));
        }
    }
}
