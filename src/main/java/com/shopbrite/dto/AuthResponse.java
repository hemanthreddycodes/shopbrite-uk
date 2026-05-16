package com.shopbrite.dto;

public class AuthResponse {

    private String token;

    private String tokenType="Bearer";

    private String email;
    private String firstName;

    public AuthResponse() {}

    public AuthResponse(String token, String tokenType, String email, String firstName) {
        this.token = token;
        this.tokenType = tokenType;
        this.email = email;
        this.firstName = firstName;
    }

    // Getters and Setters
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getTokenType() { return tokenType; }
    public void setTokenType(String tokenType) { this.tokenType = tokenType; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

}
