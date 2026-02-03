package com.capus.edu.DTO;



public class LoginRequestDTO {
    private String email;
    private String rawPassword; // match your frontend field
    private String role;

    // optional if you want role-based login


    public LoginRequestDTO() {
    }

    public LoginRequestDTO(String email, String rawPassword, String role) {
        this.email = email;
        this.rawPassword = rawPassword;
        this.role = role;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRawPassword() {
        return rawPassword;
    }

    public void setRawPassword(String rawPassword) {
        this.rawPassword = rawPassword;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
