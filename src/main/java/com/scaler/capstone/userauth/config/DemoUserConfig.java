package com.scaler.capstone.userauth.config;

import com.scaler.capstone.userauth.model.User;
import com.scaler.capstone.userauth.repository.UserRepo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DemoUserConfig implements ApplicationRunner {

    private static final String DEMO_EMAIL = "demo@example.com";
    private static final String DEMO_PASSWORD = "password123";

    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final boolean enabled;

    public DemoUserConfig(
            UserRepo userRepo,
            PasswordEncoder passwordEncoder,
            @Value("${app.demo-user.enabled:false}") boolean enabled
    ) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled) {
            return;
        }

        User demoUser = userRepo.findByEmail(DEMO_EMAIL).orElseGet(User::new);
        demoUser.setFullName("Demo User");
        demoUser.setEmail(DEMO_EMAIL);
        if (demoUser.getPassword() == null || !passwordEncoder.matches(DEMO_PASSWORD, demoUser.getPassword())) {
            demoUser.setPassword(passwordEncoder.encode(DEMO_PASSWORD));
        }
        userRepo.save(demoUser);
    }
}
