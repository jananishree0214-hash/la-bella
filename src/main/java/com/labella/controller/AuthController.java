package com.labella.controller;

import com.labella.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin
public class AuthController {

    @Autowired private AuthenticationManager authManager;
    @Autowired private JwtUtil jwtUtil;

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
}
