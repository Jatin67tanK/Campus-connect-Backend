package com.capus.edu.Service;

import com.capus.edu.DTO.LoginDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.ChangePasswordDTO;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.UserRepo;
import com.capus.edu.Util.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class AuthService {

    @Autowired
    UserRepo userRepo;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private TokenBlacklistService blacklistService;

    public ResponseDTO login(LoginDTO dto) {
        User user = userRepo.findByEmail(dto.getEmail())
                .orElse(null);

        if (user == null || !passwordEncoder.matches(dto.getRawPassword(), user.getPassword())) {
            return new ResponseDTO("ERROR", "Invalid credentials", null);
        }

        // ✅ Role check
        if (!user.getRole().name().equalsIgnoreCase(dto.getRole().name())) {
            return new ResponseDTO("ERROR", "Role does not match", null);
        }

        String token = jwtUtils.generateToken(user.getUsername(), user.getRole().name());

        // ✅ Wrap token inside data object
        Map<String, String> data = new HashMap<>();
        data.put("token", token);

        return new ResponseDTO("SUCCESS", "Login successful", data);
    }

    public ResponseDTO logout(String token) {
        blacklistService.addToBlacklist(token);
        return new ResponseDTO("SUCCESS", "Logout successful", null);
    }

    public ResponseDTO changePassword(ChangePasswordDTO dto) {
        User user = userRepo.findByEmail(dto.getEmail())
                .orElse(null);
        if(user == null) return new ResponseDTO("ERROR", "User not found", null);

        if(!passwordEncoder.matches(dto.getOldPassword(), user.getPassword()))
            return new ResponseDTO("ERROR", "Old password incorrect", null);

        user.setPassword(passwordEncoder.encode(dto.getNewPassword()));
        userRepo.save(user);
        return new ResponseDTO("SUCCESS", "Password changed successfully", null);
    }
}
