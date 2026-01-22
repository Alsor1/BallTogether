/** Clasa pentru UserService
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.service;

import com.balltogether.backend.entity.Users;
import com.balltogether.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Users> findByEmail(String email) {
        // Foloseste SQL native: SELECT * FROM users WHERE email = :email
        return userRepository.findByEmailNative(email);
    }

    public boolean checkPassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    public void registerUser(Users user) {
        // Verificare cu SQL native
        if (userRepository.findByEmailNative(user.getEmail()).isPresent()) {
            throw new IllegalStateException("Email already taken");
        }
        // INSERT SQL native: INSERT INTO users (full_name, email, password_hash, role) VALUES (...)
        String encodedPassword = passwordEncoder.encode(user.getPasswordHash());
        userRepository.insertUserNative(
            user.getFullName(),
            user.getEmail(),
            encodedPassword,
            user.getRole() != null ? user.getRole() : "User"
        );
    }
}