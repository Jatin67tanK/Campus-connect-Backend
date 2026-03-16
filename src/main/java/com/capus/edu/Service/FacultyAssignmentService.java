package com.capus.edu.Service;

import com.capus.edu.DTO.AssignmentCreateDTO;
import com.capus.edu.DTO.AssignmentDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class FacultyAssignmentService {

    private final AssignmentRepo assignmentRepo;
    private final SubjectRepo subjectRepo;
    private final FacultyProfileRepo facultyRepo;
    private final UserRepo userRepo;

    private static final String UPLOAD_DIR = "uploads/assignments/";

    // ── CREATE ASSIGNMENT ──────────────────────────────────────────────
    @Transactional
    public ResponseDTO createAssignment(String username, AssignmentCreateDTO dto) {
        User user = userRepo.findByUsername(username);
        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        Subject subject = subjectRepo.findById(dto.getSubjectId())
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        // Save file
        String filePath = saveFile(dto.getFile());

        Assignment assignment = new Assignment();
        assignment.setAssignmentTitle(dto.getAssignmentTitle());
        assignment.setDescription(dto.getDescription());
        assignment.setDueDate(dto.getDueDate());
        assignment.setSubject(subject);
        assignment.setFilePath(filePath);
        assignment.setUploadedBy(faculty);

        Assignment saved = assignmentRepo.save(assignment);

        return ResponseDTO.success("Assignment created successfully",
                convertToDTO(saved));
    }

    // ── GET ALL ASSIGNMENTS BY FACULTY ─────────────────────────────────
    public ResponseDTO getMyAssignments(String username) {
        User user = userRepo.findByUsername(username);
        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        List<Assignment> assignments = assignmentRepo
                .findByUploadedByOrderByCreatedAtDesc(faculty);

        // ✅ FIX: Use lambda instead of method reference
        List<AssignmentDTO> dtos = assignments.stream()
                .map(a -> convertToDTO(a))  // ← FIXED
                .collect(Collectors.toList());

        return ResponseDTO.success("Assignments fetched", dtos);
    }

    // ── GET ASSIGNMENTS FOR A SUBJECT ──────────────────────────────────
    public ResponseDTO getAssignmentsBySubject(Long subjectId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        List<Assignment> assignments = assignmentRepo.findBySubject(subject);

        // ✅ FIX: Use lambda instead of method reference
        List<AssignmentDTO> dtos = assignments.stream()
                .map(a -> convertToDTO(a))  // ← FIXED
                .collect(Collectors.toList());

        return ResponseDTO.success("Assignments fetched", dtos);
    }

    // ── DELETE ASSIGNMENT ──────────────────────────────────────────────
    @Transactional
    public ResponseDTO deleteAssignment(Long assignmentId) {
        Assignment assignment = assignmentRepo.findById(assignmentId)
                .orElseThrow(() -> new NotFoundException("Assignment not found"));

        // Delete file
        try {
            Files.deleteIfExists(Paths.get(assignment.getFilePath()));
        } catch (IOException e) {
            System.err.println("Failed to delete file: " + e.getMessage());
        }

        assignmentRepo.delete(assignment);
        return ResponseDTO.success("Assignment deleted successfully", null);
    }

    // ── HELPER: Save File ──────────────────────────────────────────────
    private String saveFile(MultipartFile file) {
        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String filename = UUID.randomUUID() + "_" +
                    file.getOriginalFilename();
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath,
                    StandardCopyOption.REPLACE_EXISTING);

            return UPLOAD_DIR + filename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + e.getMessage());
        }
    }

    // ── HELPER: Convert to DTO ─────────────────────────────────────────
    private AssignmentDTO convertToDTO(Assignment a) {
        AssignmentDTO dto = new AssignmentDTO();
        dto.setAssignmentId(a.getAssignmentId());
        dto.setAssignmentTitle(a.getAssignmentTitle());
        dto.setDescription(a.getDescription());
        dto.setFilePath(a.getFilePath());
        dto.setDueDate(a.getDueDate());
        dto.setSubjectId(a.getSubject().getSubjectId());
        dto.setSubjectName(a.getSubject().getSubjectName());

        // ✅ NULL SAFETY CHECK
        if (a.getSubject().getClassMaster() != null &&
                a.getSubject().getClassMaster().getCourse() != null) {
            dto.setClassName(a.getSubject().getClassMaster().getCourse().getCourseName() +
                    " Sem " + a.getSubject().getClassMaster().getSemester());
        } else {
            dto.setClassName("N/A");
        }

        dto.setUploadedByName(a.getUploadedBy().getFacultyName());
        return dto;
    }
}