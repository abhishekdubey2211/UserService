package com.jodo.user;
import com.jodo.user.model.dto.EndUserDTO;
import com.jodo.user.repository.EndUserRepository;
import com.jodo.user.service.EndUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner createDefaultUser(EndUserService userService, EndUserRepository userRepository) {
        return args -> {
            // Check if user already exists (avoid duplicates)
            if (userRepository.existsByUserName("admin")) {
                return;
            }
            EndUserDTO user = new EndUserDTO();
            user.setUserName("abhishek");
            user.setFirstName("Abhishek");
            user.setMiddleName("Dinesh");
            user.setLastName("Dubey");
            user.setEmailId("abdubey42@gmail.com");
            user.setContactNo("8850014998");
            user.setDateOfBirth(LocalDate.of(1990, 1, 1));
            user.setProfileImage(null);
            user.setAbout("Default system administrator");
            user.setPassword("Abhi@22112000"); // will be encoded inside service
            userService.createUser(user);

            System.out.println("✅ Default admin user created successfully");
        };
    }
}
