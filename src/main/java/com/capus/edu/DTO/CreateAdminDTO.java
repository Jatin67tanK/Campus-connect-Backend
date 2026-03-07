package com.capus.edu.DTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CreateAdminDTO {
    public String username;
    public String email;
    public String password;
    public String fullName;
    public String phone;


}

