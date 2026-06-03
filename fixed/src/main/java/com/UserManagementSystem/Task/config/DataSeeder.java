package com.UserManagementSystem.Task.config;

import com.UserManagementSystem.Task.entity.Role;
import com.UserManagementSystem.Task.entity.User;
import com.UserManagementSystem.Task.repository.RoleRepository;
import com.UserManagementSystem.Task.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Seeds roles and ONE default admin on first startup only.
 * All other users must be created via the API.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository,
                      UserRepository userRepository,
                      PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Seed roles
        Role adminRole   = seedRole("Admin");
        Role managerRole = seedRole("Manager");
        Role userRole    = seedRole("User");

        // Seed ONE default admin — only if no admin exists yet
        if (!userRepository.existsByEmail("admin@example.com")) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRoles(Set.of(adminRole));
            userRepository.save(admin);
            System.out.println("✅ Default admin created: admin@example.com / Admin@123");
        }
    }

    private Role seedRole(String name) {
        return roleRepository.findByName(name).orElseGet(() -> {
            Role role = new Role();
            role.setName(name);
            return roleRepository.save(role);
        });
    }
}
