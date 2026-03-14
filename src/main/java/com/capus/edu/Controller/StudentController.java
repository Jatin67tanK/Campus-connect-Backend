package com.capus.edu.Controller;


import com.capus.edu.DTO.FeedbackDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.NoticeService;
import com.capus.edu.Service.StudentService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/student")
@AllArgsConstructor
public class StudentController {

    private StudentService studentService;
    private final NoticeService noticeService;


    @GetMapping("/profile")
    public ResponseEntity<ResponseDTO> getProfile(Principal principal) {
        return ResponseEntity.ok(studentService.getStudentProfile(principal.getName()));
    }

    @GetMapping("/profile/{id}")
    public ResponseDTO getProfile(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @GetMapping("/attendance/{id}")
    public ResponseDTO getAttendance(@PathVariable Long id) {
        return studentService.getAttendance(id);
    }

    @GetMapping("/fees/{id}")
    public ResponseDTO getFees(@PathVariable Long id) {
        return studentService.getFees(id);
    }

    @PostMapping("/payment/initiate/{id}")
    public ResponseDTO initiatePayment(@PathVariable Long id, @RequestParam Double amount) {
        return studentService.initiatePayment(id, amount);
    }

    @PostMapping("/payment/verify/{id}")
    public ResponseDTO verifyPayment(@PathVariable Long id, @RequestParam String transactionId) {
        return studentService.verifyPayment(id, transactionId);
    }

    @GetMapping("/receipt/{id}")
    public ResponseDTO getReceipt(@PathVariable Long id) {
        return studentService.getReceipt(id);
    }

    @GetMapping("/assignments/{id}")
    public ResponseDTO getAssignments(@PathVariable Long id) {
        return studentService.getAssignments(id);
    }

    @GetMapping("/materials/{id}")
    public ResponseDTO getMaterials(@PathVariable Long id) {
        return studentService.getMaterials(id);
    }

    @GetMapping("/results/{id}")
    public ResponseDTO getResults(@PathVariable Long id) {
        return studentService.getResults(id);
    }

    @PostMapping("/feedback/{id}")
    public ResponseDTO submitFeedback(@PathVariable Long id, @RequestBody FeedbackDTO dto) {
        return studentService.submitFeedback(id, dto);
    }
    @GetMapping("/timetable")
    public ResponseEntity<ResponseDTO> getMyTimetable(Principal principal) {
        return ResponseEntity.ok(studentService.getMyTimetable(principal.getName()));
    }
    @GetMapping("/notices")
    public ResponseEntity<ResponseDTO> getAll() {
        return ResponseEntity.ok(noticeService.getAllNotices());
    }

    @GetMapping("/feedback/{id}")
    public ResponseDTO getFeedback(@PathVariable Long id) {
        return studentService.getFeedback(id);
    }

    @GetMapping("/faculty/{id}")
    public ResponseDTO getFacultyInfo(@PathVariable Long id) {
        return studentService.getFacultyInfo(id);
    }
}
