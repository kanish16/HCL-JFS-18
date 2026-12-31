package com.example.jwtsecurity.config;

import com.example.jwtsecurity.model.Role;
import com.example.jwtsecurity.model.User;
import com.example.jwtsecurity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminUserInitializer {

    @Bean
    CommandLineRunner createConfiguredAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${app.admin.username:}") String username,
            @Value("${app.admin.password:}") String password) {
        return args -> {
            if (username.isBlank() && password.isBlank()) {
                return;
            }
            if (username.isBlank() || password.isBlank()) {
                throw new IllegalStateException("Set both ADMIN_USERNAME and ADMIN_PASSWORD to bootstrap an admin");
            }
            if (!userRepository.existsByUsername(username)) {
                userRepository.save(new User(username, passwordEncoder.encode(password), Role.ADMIN));
            }
        };
    }
}
