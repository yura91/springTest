package com.example.springlearning;

import com.example.springlearning.model.Role;
import com.example.springlearning.model.User;
import com.example.springlearning.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initUsers(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (userRepository.findByUsername("student").isEmpty()) {
                User student = new User(
                        "student",
                        passwordEncoder.encode("student123")
                );

                student.getRoles().add(Role.ROLE_USER);

                userRepository.save(student);
            }

            if (userRepository.findByUsername("admin").isEmpty()) {
                User admin = new User(
                        "admin",
                        passwordEncoder.encode("admin123")
                );

                admin.getRoles().add(Role.ROLE_USER);
                admin.getRoles().add(Role.ROLE_ADMIN);

                userRepository.save(admin);
            }
        };
    }
}
