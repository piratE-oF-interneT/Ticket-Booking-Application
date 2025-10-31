package com.kp.user_service.startup;

import com.kp.user_service.Repository.UserRepository;
import com.kp.user_service.clients.WalletClient;
import com.kp.user_service.entities.User;
import com.kp.user_service.enums.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserBootstrap implements CommandLineRunner {
    private final UserRepository userRepo;

    private final WalletClient walletClient;

    @Override
    public void run(String... args) {
        createIfNotExists(
                "admin@example.com",
                "ChangeMeAdmin123!",
                "Admin",
                "ROLE_ADMIN",
                10000.0

        );

        createIfNotExists(
                "kartikpandey1164@gmail.com",
                "ChangeMeUser123!",
                "kartik pandey",
                "ROLE_USER",
                10000.0
        );
    }

    private void createIfNotExists(String email, String rawPassword, String name, String role, Double initialBalance) {
        User existing = userRepo.findByEmail(email);
        if (existing == null) {
            User u = new User();
            u.setEmail(email);
            u.setPassword(rawPassword);
            u.setName(name);
            u.setRole(Role.valueOf(role));
            userRepo.save(u);
            System.out.println("Bootstrap user created: " + email + " with role " + role);

            try {
                walletClient.createWallet(u.getId(), initialBalance);
                System.out.println("Wallet created for user " + email + " with balance " + initialBalance);
            } catch (Exception ex) {
                System.err.println("Failed to create wallet for " + email + ": " + ex.getMessage());
            }
        } else {
            System.out.println("Bootstrap user already exists: " + email);
        }
    }
}
