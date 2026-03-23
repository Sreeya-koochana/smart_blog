package com.smartblog.service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.smartblog.dto.auth.AuthRequest;
import com.smartblog.dto.auth.AuthResponse;
import com.smartblog.dto.auth.RegisterRequest;
import com.smartblog.model.User;
import com.smartblog.repository.UserRepository;

@Service
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  // REGISTER
  public void register(RegisterRequest req) {

    if (userRepository.existsByUsername(req.getUsername())) {
      throw new RuntimeException("Username already exists");
    }

    if (userRepository.existsByEmail(req.getEmail())) {
      throw new RuntimeException("Email already exists");
    }

    User user = new User();
    user.setUsername(req.getUsername());
    user.setEmail(req.getEmail());

    user.setPasswordHash(passwordEncoder.encode(req.getPassword()));

    userRepository.save(user);
  }

  // LOGIN
  public AuthResponse login(AuthRequest req) {

    Optional<User> userOpt = userRepository.findByUsername(req.getUsername());

    if (userOpt.isEmpty()) {
      throw new RuntimeException("Invalid username");
    }

    User user = userOpt.get();

    if (!passwordEncoder.matches(req.getPassword(), user.getPasswordHash())) {
      throw new RuntimeException("Invalid password");
    }

    Set<String> roles = new HashSet<>();

    return new AuthResponse(
        "dummy-token",
        "Bearer",
        user.getUsername(),
        roles
    );
  }
}