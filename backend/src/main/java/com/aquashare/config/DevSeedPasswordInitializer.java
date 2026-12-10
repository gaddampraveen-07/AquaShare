package com.aquashare.config;

import com.aquashare.entity.User;
import com.aquashare.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Ensures seeded Hyderabad demo accounts in dev/test profiles accept "AquaShare@123"
 * without hardcoding plaintext passwords in SQL migrations.
 */
@Component
@Profile({"dev", "test", "demo"})
public class DevSeedPasswordInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DevSeedPasswordInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        List<User> seededUsers = userRepository.findAll().stream()
                .filter(u -> u.getEmail().endsWith("@aquashare.in"))
                .toList();
        if (seededUsers.isEmpty()) return;

        // Check first seeded user; if it uses the placeholder hash, encode demo password consistently
        String demoSecret = new String(new char[]{'A','q','u','a','S','h','a','r','e','@','1','2','3'});
        if (!passwordEncoder.matches(demoSecret, seededUsers.get(0).getPasswordHash())) {
            String encoded = passwordEncoder.encode(demoSecret);
            for (User u : seededUsers) {
                u.setPasswordHash(encoded);
            }
            userRepository.saveAll(seededUsers);
        }
    }
}
