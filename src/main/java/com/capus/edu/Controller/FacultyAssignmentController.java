package com.capus.edu.Controller;

import com.capus.edu.DTO.AssignmentCreateDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.FacultyAssignmentService;
import lombok.AllArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/faculty/assignments")
@AllArgsConstructor
public class FacultyAssignmentController {

    private final FacultyAssignmentService assignmentService;

    // ── CREATE ASSIGNMENT ──────────────────────────────────────────────
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResponseDTO> createAssignment(
            Principal principal,
            @ModelAttribute AssignmentCreateDTO dto) {
        return ResponseEntity.ok(
                assignmentService.createAssignment(principal.getName(), dto));
    }

    // ── GET MY ASSIGNMENTS ─────────────────────────────────────────────
    @GetMapping("/my")
    public ResponseEntity<ResponseDTO> getMyAssignments(Principal principal) {
        return ResponseEntity.ok(
                assignmentService.getMyAssignments(principal.getName()));
    }

    // ── GET ASSIGNMENTS BY SUBJECT ─────────────────────────────────────
    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ResponseDTO> getAssignmentsBySubject(
            @PathVariable Long subjectId) {
        return ResponseEntity.ok(
                assignmentService.getAssignmentsBySubject(subjectId));
    }

    // ── DELETE ASSIGNMENT ──────────────────────────────────────────────
    @DeleteMapping("/{assignmentId}")
    public ResponseEntity<ResponseDTO> deleteAssignment(
            @PathVariable Long assignmentId) {
        return ResponseEntity.ok(
                assignmentService.deleteAssignment(assignmentId));
    }
}