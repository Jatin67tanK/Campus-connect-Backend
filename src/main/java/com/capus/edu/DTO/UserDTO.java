package com.capus.edu.DTO;

import com.capus.edu.Model.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserDTO {

    private String email; // ✅ use email
    private String rawPassword;
    private Role role;

    public UserDTO() {}


    public void setEmail(String email) { this.email = email; }

    public void setRawPassword(String rawPassword) { this.rawPassword = rawPassword; }

    public void setRole(Role role) { this.role = role; }
}
