package com.example.demo.config;

import com.example.demo.model.Cake;
import com.example.demo.model.CakeCategory;
import com.example.demo.model.AppUser;
import com.example.demo.model.UserRole;
import com.example.demo.repository.CakeRepository;
import com.example.demo.repository.UserRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CakeRepository cakeRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CakeRepository cakeRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.cakeRepository = cakeRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();

        if (cakeRepository.count() > 0) {
            return;
        }

        cakeRepository.save(new Cake("Strawberry Dream Cake", "Vanilla sponge with strawberry cream.",
                new BigDecimal("899.00"), 8, CakeCategory.BIRTHDAY, "Vanilla, Strawberry, Ube", "6 inch, 8 inch"));
        cakeRepository.save(new Cake("Classic Chocolate Truffle", "Rich chocolate layers with ganache.",
                new BigDecimal("1099.00"), 6, CakeCategory.BIRTHDAY, "Chocolate, Mocha", "6 inch, 8 inch, 10 inch"));
        cakeRepository.save(new Cake("Elegant White Wedding Cake", "Tiered buttercream cake for celebrations.",
                new BigDecimal("4500.00"), 3, CakeCategory.WEDDING, "Vanilla, Lemon, Red Velvet", "2 tier, 3 tier"));
        cakeRepository.save(new Cake("Butter Croissant", "Flaky pastry baked fresh daily.",
                new BigDecimal("120.00"), 24, CakeCategory.PASTRY, "Plain, Almond", "Single"));
        cakeRepository.save(new Cake("Red Velvet Cupcake", "Cream cheese frosting and cocoa sponge.",
                new BigDecimal("95.00"), 30, CakeCategory.CUPCAKE, "Red Velvet", "Single, Box of 6"));
    }

    private void seedUsers() {
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(new AppUser("admin", passwordEncoder.encode("admin123"), "Store Admin", UserRole.ADMIN));
        }
        if (!userRepository.existsByUsername("cashier")) {
            userRepository.save(new AppUser("cashier", passwordEncoder.encode("cashier123"), "Front Counter", UserRole.CASHIER));
        }
    }
}
