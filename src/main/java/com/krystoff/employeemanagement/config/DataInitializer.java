package com.krystoff.employeemanagement.config;

import com.krystoff.employeemanagement.model.Role;
import com.krystoff.employeemanagement.model.User;
import com.krystoff.employeemanagement.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedUsers(UserRepository userRepository,
                                       PasswordEncoder passwordEncoder,
                                       @Value("${APP_USER_PASSWORD}") String userPassword,
                                       @Value("${APP_ADMIN_PASSWORD}") String adminPassword) {
        return args -> {
            if (!userRepository.existsByUsername("bossman")) {
                User user = new User("bossman", passwordEncoder.encode(userPassword), Role.USER);
                userRepository.save(user);
            }

            if (!userRepository.existsByUsername("admin")) {
                User admin = new User("admin", passwordEncoder.encode(adminPassword), Role.ADMIN);
                userRepository.save(admin);
            }
        };
    }
}
