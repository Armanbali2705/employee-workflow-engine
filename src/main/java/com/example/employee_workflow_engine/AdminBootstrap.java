package com.example.employee_workflow_engine;

import com.example.employee_workflow_engine.user.Role;
import com.example.employee_workflow_engine.user.User;
import com.example.employee_workflow_engine.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminBootstrap {

    @Bean
    CommandLineRunner createInitialAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.bootstrap.admin.email}") String email,
            @Value("${app.bootstrap.admin.password}") String password) {

        return args -> {
            if (userRepository.count() == 0) {
                User admin = new User();

                admin.setEmail(email.trim().toLowerCase());
                admin.setPassword(passwordEncoder.encode(password));
                admin.setFirstName("System");
                admin.setLastName("Administrator");
                admin.setRole(Role.ADMIN);
                admin.setActive(true);

                userRepository.save(admin);

                System.out.println("Initial administrator created.");
            }
        };
    }
}