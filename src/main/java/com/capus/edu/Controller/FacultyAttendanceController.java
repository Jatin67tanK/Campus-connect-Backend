package com.capus.edu.Controller;

import com.capus.edu.DTO.AttendanceMarkDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.FacultyAttendanceService;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;

@RestController
@RequestMapping("/faculty/attendance")
@AllArgsConstructor
public class FacultyAttendanceController {

    private final FacultyAttendanceService attendanceService;

    // ── GET STUDENTS FOR SUBJECT ───────────────────────────────────────
    @GetMapping("/students/{subjectId}")
    public ResponseEntity<ResponseDTO> getStudents(@PathVariable Long subjectId) {
        return ResponseEntity.ok(attendanceService.getStudentsForSubject(subjectId));
    }

    // ── MARK ATTENDANCE ────────────────────────────────────────────────
    // In FacultyAttendanceController.java
    @PostMapping("/mark")
    public ResponseEntity<ResponseDTO> markAttendance(
            Principal principal,
            @RequestBody AttendanceMarkDTO dto) {
        if (principal == null) {
            return ResponseEntity.status(401).body(ResponseDTO.error("User not authenticated", null));
        }
        return ResponseEntity.ok(attendanceService.markAttendance(principal.getName(), dto));
    }

    // ── GET ATTENDANCE BY DATE ─────────────────────────────────────────
    @GetMapping("/date")
    public ResponseEntity<ResponseDTO> getAttendanceByDate(
            @RequestParam Long subjectId,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(
                attendanceService.getAttendanceByDate(subjectId, date));
    }

    // ── GET ALL ATTENDANCE FOR SUBJECT ─────────────────────────────────
    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<ResponseDTO> getAllAttendance(@PathVariable Long subjectId) {
        return ResponseEntity.ok(
                attendanceService.getAllAttendanceForSubject(subjectId));
    }

}