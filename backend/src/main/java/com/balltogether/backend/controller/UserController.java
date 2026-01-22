/** Clasa pentru UserController
 * @author Avram Sorin-Alexandru
 * @version 10 January 2026
 */
package com.balltogether.backend.controller;

import com.balltogether.backend.dto.LoginRequest;
import com.balltogether.backend.dto.RegisterRequest;
import com.balltogether.backend.entity.Users;
import com.balltogether.backend.repository.UserRepository;
import com.balltogether.backend.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping
    public ResponseEntity<List<Users>> getAllUsers() {
        // Foloseste SQL native: SELECT * FROM users
        return ResponseEntity.ok(userRepository.findAllNative());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Users> getUserById(@PathVariable Long id) {
        // Foloseste SQL native: SELECT * FROM users WHERE user_id = :id
        return userRepository.findByIdNative(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest request) {
        try {
            // Verificare cu SQL native
            if (userRepository.findByEmailNative(request.getEmail()).isPresent()) {
                return ResponseEntity.badRequest().body("Email already registered");
            }

            // INSERT SQL native: INSERT INTO users (full_name, email, password_hash, role) VALUES (...)
            String encodedPassword = passwordEncoder.encode(request.getPassword());
            userRepository.insertUserNative(
                request.getFullName(),
                request.getEmail(),
                encodedPassword,
                "User"  // Rol implicit
            );
            
            return ResponseEntity.ok("User registered successfully");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Registration failed: " + e.getMessage());
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@RequestBody LoginRequest request) {
        try {
            // Foloseste SQL native: SELECT * FROM users WHERE email = :email
            Optional<Users> userOpt = userRepository.findByEmailNative(request.getEmail());

            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest().body("User not found");
            }

            Users user = userOpt.get();

            if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
                return ResponseEntity.badRequest().body("Invalid password");
            }

            // Return user data
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.getId());
            response.put("email", user.getEmail());
            response.put("fullName", user.getFullName());
            response.put("role", user.getRole() != null ? user.getRole() : "User");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Login failed: " + e.getMessage());
        }
    }

    // Endpoint pentru cautare utilizatori dupa nume (SQL native cu LIKE)
    @GetMapping("/search")
    public ResponseEntity<List<Users>> searchUsers(@RequestParam String name) {
        // Foloseste SQL native cu LIKE: SELECT * FROM users WHERE full_name LIKE '%:name%'
        return ResponseEntity.ok(userRepository.findByNameContainingNative(name));
    }

    // Endpoint pentru filtrare utilizatori dupa rol (SQL native)
    @GetMapping("/role/{role}")
    public ResponseEntity<List<Users>> getUsersByRole(@PathVariable String role) {
        // Foloseste SQL native: SELECT * FROM users WHERE role = :role
        return ResponseEntity.ok(userRepository.findByRoleNative(role));
    }
}