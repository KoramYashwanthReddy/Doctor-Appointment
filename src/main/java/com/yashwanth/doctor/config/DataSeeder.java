package com.yashwanth.doctor.config;

import com.yashwanth.doctor.entity.User;
import com.yashwanth.doctor.entity.Role;
import com.yashwanth.doctor.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AdminProperties adminProperties;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      AdminProperties adminProperties) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminProperties = adminProperties;
    }

    @Override
    public void run(String... args) throws Exception {
        if (!adminProperties.isEnabled()) {
            System.out.println("ℹ️ Default admin seeding is disabled.");
            return;
        }

        String email = normalize(adminProperties.getEmail());
        String name = adminProperties.getName() == null || adminProperties.getName().isBlank()
                ? "System Admin"
                : adminProperties.getName().trim();
        String password = adminProperties.getPassword();

        if (email.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException("app.admin.email and app.admin.password must be configured");
        }

        User admin = userRepository.findByEmail(email).orElseGet(User::new);
        admin.setName(name);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);

        userRepository.save(admin);

        System.out.println("✅ Default ADMIN ready: " + email);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase();
    }
}
