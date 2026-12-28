
package com.erk.erk_backend.controller;

import com.erk.erk_backend.service.AuthService;

import jakarta.servlet.http.HttpSession;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody Map<String, String> request,
            HttpSession session) {

        String username = request.get("username");
        String password = request.get("password");

        if (username == null || password == null ||
                username.isBlank() || password.isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Username and password are required"));
        }

        boolean authenticated = authService.login(username, password);

        if (authenticated) {
            session.setAttribute("ERK_ADMIN", username);

            return ResponseEntity.ok(
                    Map.of("message", "Login successful")
            );
        }

        return ResponseEntity.status(401)
                .body(Map.of("message", "Incorrect username or password"));
    }

    // CHECK LOGIN SESSION
    @GetMapping("/me")
    public ResponseEntity<?> checkLogin(HttpSession session) {

        Object username = session.getAttribute("ERK_ADMIN");

        if (username == null) {
            return ResponseEntity.status(401)
                    .body(Map.of("authenticated", false));
        }

        return ResponseEntity.ok(
                Map.of("authenticated", true, "username", username)
        );
    }

    // LOGOUT
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {

        session.invalidate();

        return ResponseEntity.ok(
                Map.of("message", "Logged out successfully")
        );
    }
}
