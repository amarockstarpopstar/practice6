package com.example.sasavotprime.config;

import com.example.sasavotprime.model.*;
import com.example.sasavotprime.repository.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder,
                                      CategoryRepository categoryRepository, BrandRepository brandRepository,
                                      SupplierRepository supplierRepository, ProductRepository productRepository,
                                      JdbcTemplate jdbcTemplate) {
        return args -> {
            // Fix schema and data issues
            try {
                // Ensure quantity column exists
                try {
                    jdbcTemplate.execute("ALTER TABLE products ADD COLUMN IF NOT EXISTS quantity INTEGER DEFAULT 0");
                } catch (Exception e) {
                    System.out.println("Column quantity might already exist or error adding it: " + e.getMessage());
                }
                
                // Update null quantities
                jdbcTemplate.update("UPDATE products SET quantity = 0 WHERE quantity IS NULL");
            } catch (Exception e) {
                System.out.println("Database migration warning: " + e.getMessage());
            }

            // Initialize Roles
            Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> roleRepository.save(new Role("ADMIN")));
            Role managerRole = roleRepository.findByName("MANAGER").orElseGet(() -> roleRepository.save(new Role("MANAGER")));
            Role userRole = roleRepository.findByName("USER").orElseGet(() -> roleRepository.save(new Role("USER")));

            // Initialize Users
            createUserIfNotFound(userRepository, passwordEncoder, "admin", "admin", adminRole);
            createUserIfNotFound(userRepository, passwordEncoder, "manager", "manager", managerRole);
            createUserIfNotFound(userRepository, passwordEncoder, "user", "user", userRole);
            
            // Additional Users
            createUserIfNotFound(userRepository, passwordEncoder, "alice", "password", userRole);
            createUserIfNotFound(userRepository, passwordEncoder, "bob", "password", userRole);
            createUserIfNotFound(userRepository, passwordEncoder, "charlie", "password", managerRole);

            if (categoryRepository.count() == 0) {
                Category faucets = new Category();
                faucets.setName("Faucets");
                categoryRepository.save(faucets);

                Category mixers = new Category();
                mixers.setName("Mixers");
                categoryRepository.save(mixers);

                Category showers = new Category();
                showers.setName("Showers");
                categoryRepository.save(showers);

                Brand grohe = new Brand();
                grohe.setName("Grohe");
                brandRepository.save(grohe);

                Brand hansgrohe = new Brand();
                hansgrohe.setName("Hansgrohe");
                brandRepository.save(hansgrohe);

                Brand roca = new Brand();
                roca.setName("Roca");
                brandRepository.save(roca);

                Supplier supplier1 = new Supplier();
                supplier1.setName("Plumbing Supplies Co.");
                supplier1.setContactInfo("contact@plumbingsupplies.com");
                supplierRepository.save(supplier1);

                Supplier supplier2 = new Supplier();
                supplier2.setName("Best Bathrooms Ltd.");
                supplier2.setContactInfo("info@bestbathrooms.com");
                supplierRepository.save(supplier2);

                Product p1 = new Product();
                p1.setName("Grohe Eurosmart Kitchen Faucet");
                p1.setPrice(new BigDecimal("150.00"));
                p1.setQuantity(10);
                p1.setCategory(faucets);
                p1.setBrand(grohe);
                p1.setSupplier(supplier1);
                productRepository.save(p1);

                Product p2 = new Product();
                p2.setName("Hansgrohe Focus Basin Mixer");
                p2.setPrice(new BigDecimal("120.00"));
                p2.setQuantity(5);
                p2.setCategory(mixers);
                p2.setBrand(hansgrohe);
                p2.setSupplier(supplier2);
                productRepository.save(p2);

                Product p3 = new Product();
                p3.setName("Roca Victoria Shower Mixer");
                p3.setPrice(new BigDecimal("95.50"));
                p3.setQuantity(0); // Out of stock example
                p3.setCategory(showers);
                p3.setBrand(roca);
                p3.setSupplier(supplier1);
                productRepository.save(p3);
            }
        };
    }

    private void createUserIfNotFound(UserRepository userRepository, PasswordEncoder passwordEncoder, String username, String password, Role role) {
        if (userRepository.findByUsername(username).isEmpty()) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setRoles(new HashSet<>(Collections.singletonList(role)));
            userRepository.save(user);
        }
    }
}
