package com.smartblog.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.smartblog.model.User;
import com.smartblog.repository.UserRepository;

@Configuration
public class DataInitializer {

  @Bean
  CommandLineRunner init(UserRepository repo, PasswordEncoder encoder) {
    return args -> {

      if (repo.findByUsername("admin").isEmpty()) {
        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@gmail.com");
        admin.setPasswordHash(encoder.encode("admin123"));

        repo.save(admin);
      }
    };
  }
}