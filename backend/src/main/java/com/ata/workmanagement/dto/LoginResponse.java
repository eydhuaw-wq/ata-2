package com.ata.workmanagement.dto;

public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds, String username) {
}