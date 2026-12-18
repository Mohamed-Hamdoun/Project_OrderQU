package com.university.queue.dto;

public record LoginResponse(String token, String tokenType, long expiresInSeconds, AdminResponse admin) {
}
