package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.SubjectDTO;
import com.capus.edu.Service.FacultyService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/faculty")
@AllArgsConstructor
public class FacultyController {

    private final FacultyService facultyService;

    // ── GET ALL FACULTIES (for students/admin) ─────────────────────────
    @GetMapping("/faculties")
    public ResponseEntity<ResponseDTO> getAllFaculties() {
        return ResponseEntity.ok(facultyService.getAllFaculties());
    }

    // ── GET MY PROFILE (logged-in faculty) ─────────────────────────────
    @GetMapping("/profile")
    public ResponseEntity<ResponseDTO> getMyProfile(Principal principal) {
        return ResponseEntity.ok(
                facultyService.getFacultyProfileByUsername(principal.getName())
        );
    }

    // ── GET MY SUBJECTS (logged-in faculty) ────────────────────────────
    @GetMapping("/subjects")
    public ResponseEntity<List<SubjectDTO>> getMySubjects(Principal principal) {
        List<SubjectDTO> subjects = facultyService.getFacultySubjectsByUsername(
                principal.getName()
        );
        return ResponseEntity.ok(subjects);
    }
}