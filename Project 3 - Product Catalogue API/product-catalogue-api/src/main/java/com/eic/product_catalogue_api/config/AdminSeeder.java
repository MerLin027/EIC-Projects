package com.eic.product_catalogue_api.config;

import com.eic.product_catalogue_api.auth.entity.MyUser;
import com.eic.product_catalogue_api.auth.entity.Role;
import com.eic.product_catalogue_api.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminSeeder implements ApplicationRunner
{
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    //
    @Value("${admin.name}")
    private String adminName;
    @Value("${admin.email}")
    private String adminEmail;
    @Value("${admin.password}")
    private String adminPassword;
    //
    @Override
    public void run(ApplicationArguments args) throws Exception
    {
        // Runs once, right after the app has fully started
        // Solves the "chicken and egg" problem: only an admin can manage the catalogue,
        // so the system itself has to create the first admin
        String email = adminEmail.trim().toLowerCase();
        if(repository.existsByEmail(email))
            return; // already there, don't create a duplicate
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
