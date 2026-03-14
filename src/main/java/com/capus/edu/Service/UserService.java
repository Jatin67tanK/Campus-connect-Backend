package com.capus.edu.Service;

import com.capus.edu.DTO.UserDTO;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.UserRepo;
import com.capus.edu.Util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private JwtUtils jwtUtils;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Login API
    public String login(UserDTO userDTO) {
        // Find user by email
        User user = userRepo.findByEmail(userDTO.getEmail()).orElseThrow(()-> new RuntimeException("User not found"));;

        // Check if user exists and password matches
        if(user == null || !passwordEncoder.matches(userDTO.getRawPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid Email or Password");
        }

        // Check role
        if(userDTO.getRole() != null && user.getRole() != userDTO.getRole()) {
            throw new RuntimeException("Role mismatch: You are not authorized to login as " + userDTO.getRole());
        }

        // Generate JWT token
        return jwtUtils.generateToken(user.getUsername(), user.getRole().name());
    }

}
