package com.labella.config;

import com.labella.model.AppUser;
import com.labella.repository.AppUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired private AppUserRepository userRepo;
    @Autowired private PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        if (userRepo.count() == 0) {
            userRepo.save(AppUser.builder()
                .username("admin")
                .password(encoder.encode("labella123"))
                .role("ROLE_ADMIN")
                .active(true)
                .securityQuestion("What is your boutique's nickname?")
                .securityAnswer("labella")
                .build());
            System.out.println("✅ Admin created → username: admin | password: labella123 | security answer: labella");
        } else {
            userRepo.findByUsername("admin").ifPresent(u -> {
                if (u.getSecurityAnswer() == null || u.getSecurityAnswer().isBlank()) {
                    u.setSecurityQuestion("What is your boutique's nickname?");
                    u.setSecurityAnswer("labella");
                    userRepo.save(u);
                    System.out.println("✅ Security answer backfilled for existing admin → answer: labella");
                }
            });
        }
    }
}
