package com.photostudio.dtos;

public record AuthResponseDTO(String accessToken, String tokenType, long expiresIn, String role) {
}
