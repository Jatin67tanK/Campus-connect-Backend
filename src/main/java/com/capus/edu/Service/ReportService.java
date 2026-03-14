package com.capus.edu.Service;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Model.Fee;
import com.capus.edu.Model.FeeStatus;
import com.capus.edu.Model.StudentProfile;
import com.capus.edu.Repository.FeeRepo;
import com.capus.edu.Repository.StudentRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class ReportService {

    private final FeeRepo feeRepo;
    private final StudentRepo studentRepo;

    // ── FEE REPORT ─────────────────────────────────────────────────────────
    public ResponseDTO getFeeReport() {
        List<Fee> fees = feeRepo.findAll();

        List<Map<String, Object>> report = fees.stream().map(f -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("rollNo", f.getStudent().getRollNo());
            row.put("name", f.getStudent().getFirstName() + " " + f.getStudent().getLastName());
            row.put("amount", f.getFeeAmount());
            row.put("status", f.getFeeStatus() == FeeStatus.PAID ? "Paid" : "Unpaid");
            row.put("transactionType", f.getTransactionType());
            row.put("course", f.getStudent().getClassMaster().getCourse().getCourseName());
            row.put("semester", f.getStudent().getClassMaster().getSemester());
            return row;
        }).toList();

        return ResponseDTO.success("Fee report fetched", report);
    }

    // ── RESULT REPORT ──────────────────────────────────────────────────────
    public ResponseDTO getResultReport() {
        List<StudentProfile> students = studentRepo.findByActiveTrue();

        List<Map<String, Object>> report = students.stream().map(s -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("rollNo", s.getRollNo());
            row.put("name", s.getFirstName() + " " + s.getLastName());
            row.put("semester", "Semester " + s.getClassMaster().getSemester());
            row.put("status", "Not Entered"); // TODO: update when Result model is ready
            return row;
        }).toList();

        return ResponseDTO.success("Result report fetched", report);
    }
}