package com.horstore.dto;

public class LoginRequest {
    private String username; // Khớp với name="username" trong HTML
    private String password; // Khớp với name="password" trong HTML

    // Constructor, Getters và Setters
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}