package com.vibenotes.service;

import com.vibenotes.entity.User;
import com.vibenotes.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Autowired
  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }

  public User registerUser(String username, String password) {
    if (userRepository.existsByUsername(username)) {
      throw new IllegalArgumentException("Username already exists");
    }

    User user = new User();
    user.setUsername(username);
    user.setPassword(passwordEncoder.encode(password));
    return userRepository.save(user);
  }

  public User findByUsername(String username) {
    return userRepository.findByUsername(username)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
  }

  public boolean userExists(String username) {
    return userRepository.existsByUsername(username);
  }

  public User updateProfile(String username, String description, String avatarPath) {
    User user = findByUsername(username);
    if (description != null) {
      user.setDescription(description);
    }
    if (avatarPath != null) {
      user.setAvatarPath(avatarPath);
    }
    return userRepository.save(user);
  }

  public User findById(Long id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("User not found"));
  }

  public java.util.List<User> findAllUsers() {
    return userRepository.findAll();
  }
}

