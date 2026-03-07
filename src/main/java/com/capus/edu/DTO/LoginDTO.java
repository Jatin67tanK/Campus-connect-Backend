package com.capus.edu.DTO;

import com.capus.edu.Model.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LoginDTO {

    private String email; // ✅ use email
    private String rawPassword;
    private Role role;


}
