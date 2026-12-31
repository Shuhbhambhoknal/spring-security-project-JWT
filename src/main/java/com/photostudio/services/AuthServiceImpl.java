package com.photostudio.services;

import com.photostudio.dtos.AuthResponseDTO;
import com.photostudio.dtos.LoginRequestDTO;
import com.photostudio.dtos.RegisterRequestDTO;
import com.photostudio.exception.InvalidCredentialsException;
import com.photostudio.exception.UserAlreadyExistsException;
import com.photostudio.model.User;
import com.photostudio.repository.UserRepository;
import com.photostudio.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
//AuthServiceImpl contains the actual business logic for user registration, login, and JWT token validation in your PhotoStudio application
//@Service → Marks this class as a Spring service containing business logic.
//@RequiredArgsConstructor → Automatically injects required dependencies through a constructor.
//@Transactional → Manages database transactions. If registration fails with a runtime exception, the transaction is rolled back.
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public String registerUser(RegisterRequestDTO request) {
        if (userRepository.existsByUsernameOrEmail(request.username(), request.email())) {
            throw new UserAlreadyExistsException("Username or email is already registered.");
        }

        User user = User.builder().username(request.username()).email(request.email()).password(passwordEncoder.encode(request.password())).role(request.role()).isActive(true).build();

        userRepository.save(user);
        return "User registered successfully with role: " + user.getRole();
    }

    @Override
    public AuthResponseDTO login(LoginRequestDTO request) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.username(), request.password()));

        if (!authentication.isAuthenticated()) {
            throw new InvalidCredentialsException("Invalid username or password.");
        }

        User user = userRepository.findByUsername(request.username()).orElseThrow(() -> new InvalidCredentialsException("User not found."));

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());

        return new AuthResponseDTO(token, "Bearer", jwtService.getExpirationTime(), user.getRole().name());
    }

    @Override
    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }
}