package com.capus.edu.Controller;

import com.capus.edu.DTO.FeedbackDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.StudentService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/student")
@AllArgsConstructor
public class StudentController {

    private final StudentService studentService;

    // ── PROFILE ───────────────────────────────────────────────────────────
    @GetMapping("/profile")
    public ResponseEntity<ResponseDTO> getProfile(Principal principal) {
        return ResponseEntity.ok(studentService.getStudentProfile(principal.getName()));
    }

    // ── DASHBOARD ─────────────────────────────────────────────────────────
    @GetMapping("/dashboard")
    public ResponseEntity<ResponseDTO> getDashboard(Principal principal) {
        return ResponseEntity.ok(studentService.getDashboard(principal.getName()));
    }

    // ── ATTENDANCE ────────────────────────────────────────────────────────
    @GetMapping("/attendance")
    public ResponseEntity<ResponseDTO> getAttendance(Principal principal) {
        return ResponseEntity.ok(studentService.getAttendance(principal.getName()));
    }

    // ── FEES ──────────────────────────────────────────────────────────────
    @GetMapping("/fees")
    public ResponseEntity<ResponseDTO> getFees(Principal principal) {
        return ResponseEntity.ok(studentService.getFees(principal.getName()));
    }

    // ── ASSIGNMENTS ───────────────────────────────────────────────────────
    @GetMapping("/assignments")
    public ResponseEntity<ResponseDTO> getAssignments(Principal principal) {
        return ResponseEntity.ok(studentService.getAssignments(principal.getName()));
    }

    // ── STUDY MATERIALS ───────────────────────────────────────────────────
    @GetMapping("/materials")
    public ResponseEntity<ResponseDTO> getMaterials(Principal principal) {
        return ResponseEntity.ok(studentService.getMaterials(principal.getName()));
    }

    // ── RESULTS ───────────────────────────────────────────────────────────
    @GetMapping("/results")
    public ResponseEntity<ResponseDTO> getResults(Principal principal) {
        return ResponseEntity.ok(studentService.getResults(principal.getName()));
    }

    // ── FEEDBACK ──────────────────────────────────────────────────────────
    @PostMapping("/feedback")
    public ResponseEntity<ResponseDTO> submitFeedback(
            @RequestBody FeedbackDTO dto,
            Principal principal) {
        return ResponseEntity.ok(studentService.submitFeedback(principal.getName(), dto));
    }

    @GetMapping("/feedback/history")
    public ResponseEntity<ResponseDTO> getFeedbackHistory(Principal principal) {
        return ResponseEntity.ok(studentService.getFeedbackHistory(principal.getName()));
    }

    // ── PAYMENT RECEIPTS ──────────────────────────────────────────────────
    @GetMapping("/receipts")
    public ResponseEntity<ResponseDTO> getReceipts(Principal principal) {
        return ResponseEntity.ok(studentService.getReceipts(principal.getName()));
    }

    // ── NOTICES ───────────────────────────────────────────────────────────
    @GetMapping("/notices")
    public ResponseEntity<ResponseDTO> getNotices() {
        return ResponseEntity.ok(studentService.getNotices());
    }

    // ── TIMETABLE ─────────────────────────────────────────────────────────
    @GetMapping("/timetable")
    public ResponseEntity<ResponseDTO> getTimetable(Principal principal) {
        return ResponseEntity.ok(studentService.getMyTimetable(principal.getName()));
    }
}