package com.capus.edu.DTO;

import com.capus.edu.Model.Role;

public class LoginDTO {

    private String email; // ✅ use email
    private String rawPassword;
    private Role role;

    public LoginDTO() {}

    public LoginDTO(String email, String rawPassword, Role role) {
        this.email = email;
        this.rawPassword = rawPassword;
        this.role = role;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getRawPassword() { return rawPassword; }
    public void setRawPassword(String rawPassword) { this.rawPassword = rawPassword; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }
}
