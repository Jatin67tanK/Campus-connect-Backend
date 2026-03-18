package com.capus.edu.Service;

import com.capus.edu.DTO.JwtResponseDTO;
import com.capus.edu.DTO.LoginDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.ChangePasswordDTO;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.UserRepo;
import com.capus.edu.Util.JwtUtils;
import com.capus.edu.mapper.AuthMapper;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@AllArgsConstructor
public class AuthService {


    private final UserRepo userRepo;
    private final JwtUtils jwtUtils;
    private final PasswordEncoder passwordEncoder;
    private final TokenBlacklistService blacklistService;
    private final AuthMapper authMapper; // Inject Mapper

    public ResponseDTO login(LoginDTO dto) {
        // 1. Find User
        User user = userRepo.findByEmail(dto.getEmail()).orElse(null);

        // 2. Validate Credentials
        if (user == null || !passwordEncoder.matches(dto.getRawPassword(), user.getPassword())) {
            return ResponseDTO.error("Invalid email or password", null);
        }

        // 3. Status & Role Checks
        if (!user.getActive()) {
            return ResponseDTO.error("Account is deactivated", null);
        }
        if (!user.getRole().name().equalsIgnoreCase(dto.getRole().name())) {
            return ResponseDTO.error("Incorrect portal for your role", null);
        }

        // 4. Generate Token
        String token = jwtUtils.generateToken(user.getUsername(), user.getRole().name());

        // 5. MAPPER USAGE: Build response DTO
        JwtResponseDTO response = authMapper.toAuthResponse(user, token);

        return ResponseDTO.success("Login successful", response);
    }

    public ResponseDTO changePassword(ChangePasswordDTO dto) {
        User user = userRepo.findByEmail(dto.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!passwordEncoder.matches(dto.getOldPassword(), user.getPassword())) {
            return ResponseDTO.error("Old password incorrect", null);
        }

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepo.save(user);

        return ResponseDTO.success("Password changed successfully", null);
    }
    public ResponseDTO logout(String token) {
        blacklistService.addToBlacklist(token);
        return new ResponseDTO("SUCCESS", "Logout successful", null);
    }
}
