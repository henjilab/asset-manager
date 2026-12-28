package br.com.henjilab.assetmanager.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {
}