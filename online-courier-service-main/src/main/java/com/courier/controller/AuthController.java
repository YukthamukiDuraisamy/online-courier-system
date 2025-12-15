package com.courier.controller;

import com.courier.model.User;
import com.courier.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Authentication controller for admin login.
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Admin login endpoint.
     * @param loginRequest the login credentials
     * @return response with authentication result
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        Map<String, Object> response = new HashMap<>();

        // Find user by username
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        User user = userOpt.get();

        // Verify password first
        if (!passwordEncoder.matches(password, user.getPassword())) {
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Check if user is admin
        if (!user.getRole().name().equals("ROLE_ADMIN")) {
            response.put("success", false);
            response.put("message", "Access denied. Admin privileges required.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Successful login - verified password and admin role
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("user", Map.of(
            "id", user.getId(),
            "username", user.getUsername(),
            "role", user.getRole().name()
        ));

        return ResponseEntity.ok(response);
    }

    /**
     * Customer login endpoint - allows customers to login.
     * @param loginRequest the login credentials
     * @return response with authentication result
     */
    @PostMapping("/customer/login")
    public ResponseEntity<Map<String, Object>> customerLogin(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");

        Map<String, Object> response = new HashMap<>();

        // Find user by username
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        User user = userOpt.get();

        // Verify password first
        if (!passwordEncoder.matches(password, user.getPassword())) {
            response.put("success", false);
            response.put("message", "Invalid username or password");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }

        // Allow customers and agents to login (not admin)
        if (user.getRole().name().equals("ROLE_ADMIN")) {
            response.put("success", false);
            response.put("message", "Please use the admin login page for admin access.");
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
        }

        // Successful login for customer/agent
        response.put("success", true);
        response.put("message", "Login successful");
        response.put("user", Map.of(
            "id", user.getId(),
            "username", user.getUsername(),
            "role", user.getRole().name()
        ));

        return ResponseEntity.ok(response);
    }

    /**
     * Logout endpoint.
     * @return response confirming logout
     */
    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout() {
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Logged out successfully");
        return ResponseEntity.ok(response);
    }

    /**
     * Check authentication status.
     * @return response with auth status
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> checkStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("authenticated", false);
        return ResponseEntity.ok(response);
    }

    /**
     * Customer signup endpoint.
     * @param signupRequest the signup information
     * @return response with registration result
     */
    @PostMapping("/signup")
    public ResponseEntity<Map<String, Object>> signup(@RequestBody Map<String, String> signupRequest) {
        String firstName = signupRequest.get("firstName");
        String lastName = signupRequest.get("lastName");
        String email = signupRequest.get("email");
        String phone = signupRequest.get("phone");
        String password = signupRequest.get("password");

        Map<String, Object> response = new HashMap<>();

        // Validate required fields
        if (firstName == null || firstName.trim().isEmpty() ||
            lastName == null || lastName.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            response.put("success", false);
            response.put("message", "Please fill in all required fields");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Check if username (email) already exists
        if (userRepository.findByUsername(email).isPresent()) {
            response.put("success", false);
            response.put("message", "An account with this email already exists");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        try {
            // Create new customer user
            User newUser = new User();
            newUser.setUsername(email);
            newUser.setPassword(passwordEncoder.encode(password));
            newUser.setRole(com.courier.model.UserRole.ROLE_CUSTOMER);

            User savedUser = userRepository.save(newUser);

            // Successful signup
            response.put("success", true);
            response.put("message", "Account created successfully");
            response.put("user", Map.of(
                "id", savedUser.getId(),
                "username", savedUser.getUsername(),
                "role", savedUser.getRole().name()
            ));

            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create account. Please try again.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
