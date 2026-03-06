package com.capus.edu.Controller;

import com.capus.edu.DTO.AdminCreateDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.HodService;
import com.capus.edu.Service.StudentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/hod")
@CrossOrigin(origins = "http://localhost:3000")
public class HodController {

    @Autowired private HodService hodService;
    @Autowired private StudentService studentService;

    @GetMapping("/dashboard/stats")
    public ResponseDTO getStats() {
//        long studentCount = studentRepository.count();
//        System.out.println("🔍 DEBUG: Found  students in DB.");

        return hodService.getDashboardStats();
    }

    @GetMapping("/notices")
    public ResponseDTO getNotices() {
        return hodService.getAllNotices();
    }

    @GetMapping("/admins")
    public ResponseDTO getAdmins() {
        return hodService.getAllAdmins();
    }

    @PostMapping("/admins/create")
    public ResponseDTO createAdmin(@Valid @RequestBody AdminCreateDTO dto) {
        return hodService.createAdmin(dto);
    }

    @GetMapping("/reports/fees")
    public ResponseDTO getFeeReports() {
        // Just call the service and return the result
        return hodService.getFeeReports();
    }

    @PutMapping("/admins/toggle-status/{id}")
    public ResponseDTO toggleAdminStatus(@PathVariable Long id) {
        return hodService.toggleStatus(id);
    }

    @GetMapping("/reports/results")
    public ResponseDTO getResultReports() {
        return hodService.getResultReports();
    }
}