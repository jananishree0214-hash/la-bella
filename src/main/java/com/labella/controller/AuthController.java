package com.labella.controller;

import com.labella.model.AppUser;
import com.labella.repository.AppUserRepository;
import com.labella.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired private AuthenticationManager authManager;
    @Autowired private JwtUtil jwtUtil;
    @Autowired private AppUserRepository userRepo;
    @Autowired private PasswordEncoder encoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> req) {
        try {
            authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    req.get("username"), req.get("password")));
            String token = jwtUtil.generateToken(req.get("username"));
            return ResponseEntity.ok(Map.of(
                "token", token,
                "username", req.get("username")));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401)
                .body(Map.of("error", "Invalid username or password"));
        }
    }

    // Step 1: given a username, return the security question (without revealing the answer)
    @PostMapping("/forgot-password/question")
    public ResponseEntity<?> getSecurityQuestion(@RequestBody Map<String, String> req) {
        Optional<AppUser> user = userRepo.findByUsername(req.get("username"));
        if (user.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Username not found"));
        }
        return ResponseEntity.ok(Map.of("securityQuestion", user.get().getSecurityQuestion()));
    }

    // Step 2: verify the security answer and set a new password
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> req) {
        String username = req.get("username");
        String answer = req.get("securityAnswer");
        String newPassword = req.get("newPassword");

        if (username == null || answer == null || newPassword == null || newPassword.length() < 4) {
            return ResponseEntity.status(400).body(Map.of("error", "Missing fields or password too short"));
        }

        Optional<AppUser> userOpt = userRepo.findByUsername(username);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Username not found"));
        }

        AppUser user = userOpt.get();
        String storedAnswer = user.getSecurityAnswer() == null ? "" : user.getSecurityAnswer().trim();

        if (!storedAnswer.equalsIgnoreCase(answer.trim())) {
            return ResponseEntity.status(401).body(Map.of("error", "Security answer is incorrect"));
        }

        user.setPassword(encoder.encode(newPassword));
        userRepo.save(user);

        return ResponseEntity.ok(Map.of("message", "Password reset successful"));
    }
}
