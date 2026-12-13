package com.dsu.bookapi;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
