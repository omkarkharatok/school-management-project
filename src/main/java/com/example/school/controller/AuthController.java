package com.example.school.controller;

import com.example.school.dto.LoginRequest;
import com.example.school.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthController(AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/student/login")
    public ResponseEntity<?> studentLogin(@RequestBody LoginRequest req) {
        return doLogin(req, "ROLE_STUDENT");
    }

    @PostMapping("/teacher/login")
    public ResponseEntity<?> teacherLogin(@RequestBody LoginRequest req) {
        return doLogin(req, "ROLE_TEACHER");
    }

    private ResponseEntity<?> doLogin(LoginRequest req, String expectedRole) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
            );

            // check role
            Optional<String> roleOpt = auth.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(r -> r.equals(expectedRole))
                    .findFirst();

            if (roleOpt.isEmpty()) {
                return ResponseEntity.status(403).body(Collections.singletonMap("error", "Wrong role for this login endpoint"));
            }

            String token = jwtUtil.generateToken(req.getEmail(), expectedRole);
            return ResponseEntity.ok(Map.of("token", token));
        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", "Invalid credentials"));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).body(Collections.singletonMap("error", e.getMessage()));
        }
    }
}
