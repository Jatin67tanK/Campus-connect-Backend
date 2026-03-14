package com.capus.edu.Service;

import com.capus.edu.DTO.FacultyDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.SubjectDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.Role;
import com.capus.edu.Model.User;
import com.capus.edu.Repository.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class FacultyService {

    private final FacultyProfileRepo facultyRepo;
    private final SubjectRepo subjectRepo;
    private final UserRepo userRepo;
    private final AssignmentRepo assignmentRepo;
    private final StudyMaterialRepo studyMaterialRepo;
    private final BCryptPasswordEncoder passwordEncoder;
    private final ClassesMasterRepo classesMasterRepo;

    public ResponseDTO getAllFaculties() {
        return ResponseDTO.success("Faculties fetched", facultyRepo.findAll());
    }

    public ResponseDTO getFacultyProfile(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));
        return ResponseDTO.success("Faculty profile fetched", faculty);
    }

    @Transactional
    public ResponseDTO createFaculty(FacultyDTO dto) {

        // ── 1. EMAIL UNIQUENESS ────────────────────────────────────────────
        if (userRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already registered: " + dto.getEmail(), null);
        }

        // ── 2. PHONE UNIQUENESS ────────────────────────────────────────────
        if (facultyRepo.existsByPhone(dto.getPhone())) {
            return ResponseDTO.error("Phone already registered: " + dto.getPhone(), null);
        }

        // ── 3. USERNAME (collision-safe retry loop) ────────────────────────
        String base = dto.getFacultyName().toLowerCase().replace(" ", ".")
                + dto.getPhone().substring(dto.getPhone().length() - 2);
        String username = base;
        int attempt = 0;
        while (userRepo.existsByUsername(username)) {
            attempt++;
            username = base + attempt;
        }

        // ── 4. PASSWORD ────────────────────────────────────────────────────
        String rawPassword = dto.getFacultyName().substring(0, 2)
                + "@" + dto.getPhone().substring(dto.getPhone().length() - 4);

        // ── 5. SAVE USER ───────────────────────────────────────────────────
        User user = new User();
        user.setUsername(username);
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.FACULTY);
        user.setActive(true);
        user = userRepo.save(user);

        // ── 6. RESOLVE ASSIGNED CLASSES ────────────────────────────────────
        List<ClassesMaster> assignedClasses = new ArrayList<>();
        if (dto.getClassIds() != null && !dto.getClassIds().isEmpty()) {
            assignedClasses = classesMasterRepo.findAllById(dto.getClassIds());
        }

        // ── 7. SAVE FACULTY PROFILE ────────────────────────────────────────
        FacultyProfile faculty = new FacultyProfile();
        faculty.setUser(user);
        faculty.setFacultyName(dto.getFacultyName());
        faculty.setDepartment(dto.getDepartment());
        faculty.setPhone(dto.getPhone());
        faculty.setAssignedClasses(assignedClasses);
        facultyRepo.save(faculty);

        // ── 8. RETURN CREDENTIALS ──────────────────────────────────────────
        LinkedHashMap<Object, Object> result = new LinkedHashMap<>();
        result.put("facultyId", faculty.getFacultyId());
        result.put("username", username);
        result.put("password", rawPassword);
        result.put("department", dto.getDepartment());
        result.put("assignedClasses", assignedClasses.stream()
                .map(c -> c.getCourse().getCourseName()
                        + " Sem " + c.getSemester()
                        + " Sec " + c.getSection())
                .toList());

        return ResponseDTO.success("Faculty created successfully", result);
    }

    @Transactional
    public ResponseDTO updateFaculty(Long facultyId, FacultyDTO dto) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        // ── EMAIL UNIQUENESS (exclude self via user) ───────────────────────
        User user = faculty.getUser();
        if (!user.getEmail().equals(dto.getEmail())
                && userRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already in use: " + dto.getEmail(), null);
        }

        // ── UPDATE CLASSES ─────────────────────────────────────────────────
        if (dto.getClassIds() != null) {
            List<ClassesMaster> classes = classesMasterRepo.findAllById(dto.getClassIds());
            faculty.setAssignedClasses(classes);
        }

        faculty.setFacultyName(dto.getFacultyName());
        faculty.setDepartment(dto.getDepartment());
        faculty.setPhone(dto.getPhone());

        // sync email to user table too
        user.setEmail(dto.getEmail());
        userRepo.save(user);

        facultyRepo.save(faculty);
        return ResponseDTO.success("Faculty updated successfully", null);
    }

    public ResponseDTO toggleFacultyStatus(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));
        User user = faculty.getUser();
        user.setActive(!user.getActive());
        userRepo.save(user); // save to userRepo explicitly
        return ResponseDTO.success(
                "Faculty status " + (user.getActive() ? "activated" : "deactivated"), null);
    }

    public List<SubjectDTO> getFacultySubjects(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));
        return subjectRepo.findByFaculty(faculty).stream()
                .map(s -> {
                    SubjectDTO dto = new SubjectDTO();
                    dto.setSubjectId(s.getSubjectId());
                    dto.setSubjectName(s.getSubjectName());
                    dto.setCourseId(s.getClassMaster().getCourse().getCourseId());
                    dto.setSemester(String.valueOf(s.getClassMaster().getSemester()));
                    return dto;
                })
                .collect(Collectors.toList());
    }
}