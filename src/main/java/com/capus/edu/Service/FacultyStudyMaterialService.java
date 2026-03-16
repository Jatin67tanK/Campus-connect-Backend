package com.capus.edu.Service;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.StudyMaterialCreateDTO;
import com.capus.edu.DTO.StudyMaterialDTO;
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
public class FacultyStudyMaterialService {

    private final StudyMaterialRepo materialRepo;
    private final SubjectRepo subjectRepo;
    private final FacultyProfileRepo facultyRepo;
    private final UserRepo userRepo;

    private static final String UPLOAD_DIR = "uploads/study-materials/";

    // ── CREATE STUDY MATERIAL ──────────────────────────────────────────
    @Transactional
    public ResponseDTO createMaterial(String username, StudyMaterialCreateDTO dto) {
        User user = userRepo.findByUsername(username);
        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        Subject subject = subjectRepo.findById(dto.getSubjectId())
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        String filePath = saveFile(dto.getFile());

        StudyMaterial material = new StudyMaterial();
        material.setMaterialTitle(dto.getMaterialTitle());
        material.setDescription(dto.getDescription());
        material.setSubject(subject);
        material.setFilePath(filePath);
        material.setUploadedBy(faculty);

        StudyMaterial saved = materialRepo.save(material);

        return ResponseDTO.success("Study material uploaded successfully",
                convertToDTO(saved));
    }

    // ── GET ALL MATERIALS BY FACULTY ───────────────────────────────────
    public ResponseDTO getMyMaterials(String username) {
        User user = userRepo.findByUsername(username);
        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        List<StudyMaterial> materials = materialRepo
                .findByUploadedByOrderByUploadedAtDesc(faculty);

        // ✅ FIX: Use lambda instead of method reference
        List<StudyMaterialDTO> dtos = materials.stream()
                .map(m -> convertToDTO(m))  // ← FIXED
                .collect(Collectors.toList());

        return ResponseDTO.success("Study materials fetched", dtos);
    }

    // ── GET MATERIALS FOR A SUBJECT ────────────────────────────────────
    public ResponseDTO getMaterialsBySubject(Long subjectId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        List<StudyMaterial> materials = materialRepo.findBySubject(subject);

        // ✅ FIX: Use lambda instead of method reference
        List<StudyMaterialDTO> dtos = materials.stream()
                .map(m -> convertToDTO(m))  // ← FIXED
                .collect(Collectors.toList());

        return ResponseDTO.success("Study materials fetched", dtos);
    }

    // ── DELETE MATERIAL ────────────────────────────────────────────────
    @Transactional
    public ResponseDTO deleteMaterial(Long materialId) {
        StudyMaterial material = materialRepo.findById(materialId)
                .orElseThrow(() -> new NotFoundException("Material not found"));

        try {
            Files.deleteIfExists(Paths.get(material.getFilePath()));
        } catch (IOException e) {
            System.err.println("Failed to delete file: " + e.getMessage());
        }

        materialRepo.delete(material);
        return ResponseDTO.success("Study material deleted successfully", null);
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
    private StudyMaterialDTO convertToDTO(StudyMaterial m) {
        StudyMaterialDTO dto = new StudyMaterialDTO();
        dto.setMaterialId(m.getMaterialId());
        dto.setMaterialTitle(m.getMaterialTitle());
        dto.setDescription(m.getDescription());
        dto.setFilePath(m.getFilePath());
        dto.setSubjectId(m.getSubject().getSubjectId());
        dto.setSubjectName(m.getSubject().getSubjectName());

        // ✅ NULL SAFETY CHECK
        if (m.getSubject().getClassMaster() != null &&
                m.getSubject().getClassMaster().getCourse() != null) {
            dto.setClassName(m.getSubject().getClassMaster().getCourse().getCourseName() +
                    " Sem " + m.getSubject().getClassMaster().getSemester());
        } else {
            dto.setClassName("N/A");
        }

        dto.setUploadedByName(m.getUploadedBy().getFacultyName());
        dto.setUploadedAt(m.getUploadedAt());
        return dto;
    }
}