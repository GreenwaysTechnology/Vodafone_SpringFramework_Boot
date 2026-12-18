package com.vadafone.spingboot_security.config;

import com.vadafone.spingboot_security.entity.AppUser;
import com.vadafone.spingboot_security.entity.Role;
import com.vadafone.spingboot_security.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Creates the first ADMIN account at start-up so someone can manage employees. */
@Component
@org.springframework.core.annotation.Order(1)
public class AdminSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminSeeder.class);

    private final AppUserRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String password;

    public AdminSeeder(AppUserRepository repository, PasswordEncoder passwordEncoder,
                       @Value("${app.admin.username}") String username,
                       @Value("${app.admin.password}") String password) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.password = password;
    }

    @Override
    public void run(String... args) {
        if (!repository.existsByUsername(username)) {
            repository.save(new AppUser(username, passwordEncoder.encode(password),
                    "System Administrator", null, Role.ADMIN));
            log.info("Default ADMIN user '{}' created", username);
        }
    }
}
