package com.university.queue.config;

import com.university.queue.domain.Admin;
import com.university.queue.repository.AdminRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first administrator account when the admins table is empty, so a fresh
 * installation can be signed into. The password comes from configuration
 * (BOOTSTRAP_ADMIN_PASSWORD) and is stored as a BCrypt hash - never in clear text.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final AdminRepository admins;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;
    private final String fullName;

    public DataInitializer(AdminRepository admins,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.bootstrap.admin.username:admin}") String username,
                           @Value("${app.bootstrap.admin.password:Admin@12345}") String password,
                           @Value("${app.bootstrap.admin.full-name:Queue Administrator}") String fullName) {
        this.admins = admins;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
    }

    @Override
    public void run(String... args) {
        if (admins.existsByUsername(username)) {
            return;
        }
        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setFullName(fullName);
        admin.setRole("ADMIN");
        admin.setEnabled(true);
        admins.save(admin);
        log.warn("Created the initial administrator '{}'. Change its password before using this in production.", username);
    }
}
