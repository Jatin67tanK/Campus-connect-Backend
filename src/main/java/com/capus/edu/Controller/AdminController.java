package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.StudentDTO;
import com.capus.edu.DTO.UserDTO;
import com.capus.edu.Service.StudentService;
import com.capus.edu.Service.TokenBlacklistService;
import com.capus.edu.Service.UserService;
import com.capus.edu.Util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid; // 👈 Import this!
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;


@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/u")
public class AdminController {

    @Autowired
    JwtUtils jwtUtils;

    @Autowired
    private UserService userService;

    @Autowired
    StudentService studentService;

    @Autowired
    private TokenBlacklistService blacklistService;

    /**
     * Authenticate users with validated credentials.
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody UserDTO userDTO) {
        try {
            String token = userService.login(userDTO);
            return ResponseEntity.ok(token);
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Error: " + e.getMessage());
        }
    }

    /**
     * Create a student with validated data.
     */
    @PostMapping("/create-student")
    public ResponseEntity<ResponseDTO> createStudent(@Valid @RequestBody StudentDTO studentDTO) {
        ResponseDTO response = studentService.createStudent(studentDTO);
        return ResponseEntity.ok(response);
    }

    /**
     * Logout and invalidate token.
     */
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            blacklistService.blacklistToken(token);
            return ResponseEntity.ok("Token invalidated and logged out.");
        }
        return ResponseEntity.badRequest().body("No token found");
    }
    @GetMapping("/verify-role")
    public ResponseEntity<?> verifyRole(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("No token provided");
        }
        String token = authHeader.substring(7);
        try {
            String role = jwtUtils.getRoleFromToken(token); // parse role from JWT
            return ResponseEntity.ok(Map.of("role", role));
        } catch (Exception e) {
            return ResponseEntity.status(401).body("Invalid token");
        }
    }


    @GetMapping("/get-student")
    public ResponseEntity<?> getStudent(
            @RequestParam Long studentId
    ) {
        return ResponseEntity.ok(studentService.getStudentById(studentId));
    }

    @GetMapping("/get-active-students")
    public ResponseEntity<?> getActiveStudents() {
        return ResponseEntity.ok(studentService.getActiveStudents());
    }

    @GetMapping("/get-students-by-class")
    public ResponseEntity<?> getStudentsByClass(
            @RequestParam Long classId,
            @RequestParam(defaultValue = "true") Boolean active
    ) {
        return ResponseEntity.ok(
                studentService.getStudentsByClass(classId, active)
        );
    }



}