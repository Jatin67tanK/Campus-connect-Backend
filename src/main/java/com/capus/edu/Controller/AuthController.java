package com.capus.edu.Controller;

import com.capus.edu.DTO.LoginDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.ChangePasswordDTO;
import com.capus.edu.Service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/u")
@CrossOrigin(origins = "http://localhost:3000")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public ResponseDTO login(@RequestBody LoginDTO dto) {
        return authService.login(dto);
    }

    @PostMapping("/logout")
    public ResponseDTO logout(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return authService.logout(token);
    }

    @PutMapping("/change-password")
    public ResponseDTO changePassword(@RequestBody ChangePasswordDTO dto) {
        return authService.changePassword(dto);
    }
}
