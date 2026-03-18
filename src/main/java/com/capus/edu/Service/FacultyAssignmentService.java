package com.capus.edu.Service;

import com.capus.edu.DTO.AssignmentCreateDTO;
import com.capus.edu.DTO.AssignmentDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.Assignment;
import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.Subject;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.AssignmentRepo;
import com.capus.edu.Repository.FacultyProfileRepo;
import com.capus.edu.Repository.SubjectRepo;
import com.capus.edu.Repository.UserRepo;
import com.capus.edu.mapper.StudentMapper;
import lombok.AllArgsConstructor;
import org.mapstruct.factory.Mappers;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
    // ✅ Injection via @AllArgsConstructor (Better than manual initialization)
    private final StudentMapper studentMapper = Mappers.getMapper(StudentMapper.class);

    private static final String UPLOAD_DIR = "uploads/assignments/";

    @Transactional
    public ResponseDTO createAssignment(String username, AssignmentCreateDTO dto) {
        User user = userRepo.findByUsername(username);
        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        Subject subject = subjectRepo.findById(dto.getSubjectId())
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        String filePath = saveFile(dto.getFile());

        // MAPPER: DTO -> Entity
        Assignment assignment = studentMapper.toEntity(dto);
        assignment.setSubject(subject);
        assignment.setUploadedBy(faculty);
        assignment.setFilePath(filePath);

        Assignment saved = assignmentRepo.save(assignment);

        // ✅ REUSE: Entity -> DTO
        return ResponseDTO.success("Assignment created successfully", studentMapper.toAssignmentDto(saved));
    }

    public ResponseDTO getMyAssignments(String username) {
        User user = userRepo.findByUsername(username);
        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        List<Assignment> assignments = assignmentRepo.findByUploadedByOrderByCreatedAtDesc(faculty);

        // ✅ REUSE: Streamlined mapping
        List<AssignmentDTO> dtos = assignments.stream()
                .map(studentMapper::toAssignmentDto)
                .toList();

        return ResponseDTO.success("Assignments fetched", dtos);
    }

    // ── GET ASSIGNMENTS FOR A SUBJECT ──────────────────────────────────
    public ResponseDTO getAssignmentsBySubject(Long subjectId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        List<Assignment> assignments = assignmentRepo.findBySubject(subject);

        // ✅ FIX: Use lambda instead of method reference
        List<AssignmentDTO> dtos = assignments.stream()
                .map(studentMapper::toAssignmentDto)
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
}