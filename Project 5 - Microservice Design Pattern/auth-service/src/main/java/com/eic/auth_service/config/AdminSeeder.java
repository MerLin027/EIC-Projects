package com.eic.auth_service.config;

import com.eic.auth_service.entity.MyUser;
import com.eic.auth_service.entity.Role;
import com.eic.auth_service.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first admin account on startup from the {@code admin.*} properties.
 * Does nothing if a user with that email already exists, so restarts are safe.
 */
@Slf4j
@Component
public class AdminSeeder
{
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final String adminName;
    private final String adminEmail;
    private final String adminPassword;
    //
    public AdminSeeder(UserRepository repository,
                       PasswordEncoder encoder,
                       @Value("${admin.name}") String adminName,
                       @Value("${admin.email}") String adminEmail,
                       @Value("${admin.password}") String adminPassword)
    {
        this.repository = repository;
        this.encoder = encoder;
        this.adminName = adminName;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }
    // Called when Spring Boot publishes ApplicationReadyEvent, i.e. once the app has fully started
    // Solves the "chicken and egg" problem: only an admin can manage the catalogue,
    // so the system itself has to create the first admin
    @EventListener(ApplicationReadyEvent.class)
    public void seedAdmin()
    {
        String email = adminEmail.trim().toLowerCase();
        if(repository.existsByEmail(email))
            return; // admin already exists, don't create a duplicate
        //
        MyUser admin = new MyUser();
        admin.setName(adminName);
        admin.setEmail(email);
        admin.setPassword(encoder.encode(adminPassword)); // hashed
        admin.setRole(Role.ADMIN);
        repository.save(admin);
        log.info("Admin user created: {}", email);
    }
}
