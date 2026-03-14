package com.capus.edu.Controller;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Service.ReportService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/reports")
@AllArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/fees")
    public ResponseEntity<ResponseDTO> getFeeReport() {
        return ResponseEntity.ok(reportService.getFeeReport());
    }

    @GetMapping("/results")
    public ResponseEntity<ResponseDTO> getResultReport() {
        return ResponseEntity.ok(reportService.getResultReport());
    }
}