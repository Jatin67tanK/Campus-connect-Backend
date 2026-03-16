package com.capus.edu.Service;

import com.capus.edu.DTO.FacultyDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.SubjectDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
    private final EmailService emailService;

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
        if (userRepo.existsByEmail(dto.getEmail()))
            return ResponseDTO.error("Email already registered: " + dto.getEmail(), null);

        if (facultyRepo.existsByPhone(dto.getPhone()))
            return ResponseDTO.error("Phone already registered: " + dto.getPhone(), null);

        if (dto.getFacultyName() == null || dto.getFacultyName().trim().length() < 2)
            return ResponseDTO.error("Faculty name must be at least 2 characters", null);

        String base = dto.getFacultyName().toLowerCase().replace(" ", ".")
                + dto.getPhone().substring(dto.getPhone().length() - 2);
        String username = base;
        int attempt = 0;
        while (userRepo.existsByUsername(username)) {
            username = base + (++attempt);
        }

        String rawPassword = dto.getFacultyName().substring(0, 2)
                + "@" + dto.getPhone().substring(dto.getPhone().length() - 4);

        User user = new User();
        user.setUsername(username);
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.FACULTY);
        user.setActive(true);
        user = userRepo.save(user);

        List<ClassesMaster> assignedClasses = new ArrayList<>();
        if (dto.getClassIds() != null && !dto.getClassIds().isEmpty()) {
            assignedClasses = classesMasterRepo.findAllById(dto.getClassIds());
        }

        FacultyProfile faculty = new FacultyProfile();
        faculty.setUser(user);
        faculty.setFacultyName(dto.getFacultyName());
        faculty.setDepartment(dto.getDepartment());
        faculty.setPhone(dto.getPhone());
        faculty.setAssignedClasses(assignedClasses);
        facultyRepo.save(faculty);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("facultyId",  faculty.getFacultyId());
        result.put("username",   username);
        result.put("password",   rawPassword);
        result.put("department", dto.getDepartment());
        result.put("assignedClasses", assignedClasses.stream()
                .map(c -> c.getCourse().getCourseName()
                        + " Sem " + c.getSemester()
                        + " Sec " + c.getSection())
                .toList());

        try {
            emailService.sendFacultyAdmissionEmail(
                    dto.getEmail(),
                    dto.getFacultyName(),
                    username,
                    rawPassword
            );
        } catch (Exception e) {
            System.err.println("Email send failed: " + e.getMessage());
        }

        return ResponseDTO.success("Faculty created successfully", result);
    }

    @Transactional
    public ResponseDTO updateFaculty(Long facultyId, FacultyDTO dto) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        User user = faculty.getUser();

        if (!user.getEmail().equals(dto.getEmail())
                && userRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already in use: " + dto.getEmail(), null);
        }

        if (dto.getClassIds() != null) {
            faculty.setAssignedClasses(classesMasterRepo.findAllById(dto.getClassIds()));
        }

        faculty.setFacultyName(dto.getFacultyName());
        faculty.setDepartment(dto.getDepartment());
        faculty.setPhone(dto.getPhone());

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
        userRepo.save(user);
        return ResponseDTO.success(
                "Faculty " + (user.getActive() ? "activated" : "deactivated"), null);
    }

    // ══════════════════════════════════════════════════════════════════════
    // GET FACULTY SUBJECTS BY ID
    // ══════════════════════════════════════════════════════════════════════
    public List<SubjectDTO> getFacultySubjects(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        List<Subject> subjects = subjectRepo.findByFaculty(faculty);

        return subjects.stream()
                .map(s -> convertSubjectToDTO(s))
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════════════════
    // GET FACULTY PROFILE BY USERNAME (For logged-in faculty)
    // ══════════════════════════════════════════════════════════════════════
    public ResponseDTO getFacultyProfileByUsername(String username) {
        User user = userRepo.findByUsername(username);
        if (user == null) {
            throw new NotFoundException("User not found with username: " + username);
        }

        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty profile not found"));

        return ResponseDTO.success("Faculty profile fetched", faculty);
    }

    // ══════════════════════════════════════════════════════════════════════
    // GET FACULTY SUBJECTS BY USERNAME (For logged-in faculty)
    // ══════════════════════════════════════════════════════════════════════
    public List<SubjectDTO> getFacultySubjectsByUsername(String username) {
        User user = userRepo.findByUsername(username);
        if (user == null) {
            throw new NotFoundException("User not found with username: " + username);
        }

        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty profile not found"));

        List<Subject> subjects = subjectRepo.findByFaculty(faculty);

        return subjects.stream()
                .map(s -> convertSubjectToDTO(s))
                .collect(Collectors.toList());
    }

    // ══════════════════════════════════════════════════════════════════════
    // HELPER: Convert Subject to DTO
    // ══════════════════════════════════════════════════════════════════════
    private SubjectDTO convertSubjectToDTO(Subject s) {
        SubjectDTO dto = new SubjectDTO();
        dto.setSubjectId(s.getSubjectId());
        dto.setSubjectName(s.getSubjectName());

        // Handle null safety
        if (s.getClassMaster() != null) {
            if (s.getClassMaster().getCourse() != null) {
                dto.setCourseId(s.getClassMaster().getCourse().getCourseId());
            }
            dto.setSemester(String.valueOf(s.getClassMaster().getSemester()));
        }

        return dto;
    }
}