package com.ecommerce.dto;

// Returned after successful login/register. "token" here is a simple
// per-session UUID (see AuthController) - enough to demonstrate an
// authenticated flow without pulling in a full JWT/Spring Security setup.
public class AuthResponse {
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private String token;

    public AuthResponse(Long userId, String fullName, String email, String role, String token) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.token = token;
    }

    public Long getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public String getToken() { return token; }
}
