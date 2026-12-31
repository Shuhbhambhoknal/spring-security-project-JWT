package com.photostudio.services;

import com.photostudio.dtos.AuthResponseDTO;
import com.photostudio.dtos.LoginRequestDTO;
import com.photostudio.dtos.RegisterRequestDTO;

//AuthService defines the methods for user registration, login, and JWT validation, while AuthServiceImpl contains their actual business logic

public interface AuthService {

    String registerUser(RegisterRequestDTO request);

    AuthResponseDTO login(LoginRequestDTO request);

    boolean validateToken(String token);
}
