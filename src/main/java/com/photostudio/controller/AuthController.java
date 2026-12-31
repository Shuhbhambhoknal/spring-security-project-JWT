package com.photostudio.controller;

import com.photostudio.dtos.AuthResponseDTO;
import com.photostudio.dtos.LoginRequestDTO;
import com.photostudio.dtos.RegisterRequestDTO;
import com.photostudio.services.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


//Class-Level Annotations
//@RestController → Handles REST API requests and returns JSON responses.
//@RequestMapping("/api/v1/auth") → Defines the base URL for authentication APIs.
//@RequiredArgsConstructor → Automatically creates a constructor to inject AuthService.
//@Valid → Validates request data.
//@RequestBody → Converts JSON request data into a Java object.
//@RequestParam → Reads a value from the URL query parameters.
//ResponseEntity → Returns an HTTP response with status code and body.

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    //Registers a new user by validating the request, calling AuthService, and returning a success message with HTTP 201 Created.
    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@Valid @RequestBody RegisterRequestDTO request) {
        String message = authService.registerUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("message", message));
    }

    //Authenticates user login through AuthService and returns login response details, typically including a JWT token, with HTTP 200 OK.
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
        AuthResponseDTO response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    //Checks whether the provided JWT token is valid and returns true or false
    @GetMapping("/validate")
    public ResponseEntity<Map<String, Boolean>> validateToken(@RequestParam("token") String token) {
        boolean isValid = authService.validateToken(token);
        return ResponseEntity.ok(Map.of("valid", isValid));
    }
}

