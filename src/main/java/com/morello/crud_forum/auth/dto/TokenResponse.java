package com.morello.crud_forum.auth.dto;

public record TokenResponse(String token, String type) {
    public TokenResponse(String token) { this(token, "Bearer"); }
}
