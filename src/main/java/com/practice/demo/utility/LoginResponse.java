package com.practice.demo.utility;

public class LoginResponse {
    private String Id;

    public LoginResponse(String id, String email, String token, String refreshToken) {
        Id = id;
        this.email = email;
        this.token = token;
        this.refreshToken = refreshToken;
    }

    public LoginResponse() {
    }

    public String getId() {
        return Id;
    }

    public void setId(String id) {
        Id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    private String email;
    private String token;
    private String refreshToken;

    public String getRefreshToken() {
        return refreshToken;
    }

    public void setRefreshToken(String refreshToken) {
        this.refreshToken = refreshToken;
    }
}
