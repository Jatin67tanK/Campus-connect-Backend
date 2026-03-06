package com.capus.edu.Service;

import com.capus.edu.DTO.*;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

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

    // ✅ Fetch faculty profile
    public ResponseDTO getFacultyProfile(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found with ID: " + facultyId));

        return ResponseDTO.success("Faculty profile fetched successfully", faculty);
    }

        // ✅ Fetch subjects assigned to faculty
        public List<SubjectDTO> getFacultySubjects(Long facultyId) {
            FacultyProfile faculty = facultyRepo.findById(facultyId)
                    .orElseThrow(() -> new NotFoundException("Faculty not found"));

            List<Subject> subjects = subjectRepo.findByFaculty(faculty);

            return subjects.stream()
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

    // ✅ Fetch assignments uploaded by faculty
    public ResponseDTO getAssignmentsByFaculty(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found with ID: " + facultyId));

        List<AssignmentDTO> assignments = assignmentRepo.findByUploadedBy(faculty)
                .stream()
                .map(a -> new AssignmentDTO(
                        a.getAssignmentId(),
                        a.getAssignmentTitle(),
                        a.getFilePath(),
                        a.getSubject().getSubjectName()
                ))
                .collect(Collectors.toList());

        return ResponseDTO.success("Assignments fetched successfully", assignments);
    }

    // ✅ Fetch study materials uploaded by faculty
    public ResponseDTO getMaterialsByFaculty(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found with ID: " + facultyId));

        List<StudyMaterialDTO> materials = studyMaterialRepo.findByUploadedBy(faculty)
                .stream()
                .map(m -> new StudyMaterialDTO(
                        m.getMaterialId(),
                        m.getMaterialTitle(),
                        m.getFilePath(),
                        m.getSubject().getSubjectName()
                ))
                .collect(Collectors.toList());

        return ResponseDTO.success("Study materials fetched successfully", materials);
    }

    public ResponseDTO getAllFaculties() {
        return ResponseDTO.success("Faculties fetched", facultyRepo.findAll());
    }


    @Transactional
    public ResponseDTO createFaculty(FacultyDTO dto) {

        // 1. Email uniqueness
        if (userRepo.existsByEmail(dto.getEmail())) {
            return ResponseDTO.error("Email already registered: " + dto.getEmail(), null);
        }

        // 2. Generate username and password
        String username = dto.getFacultyName().toLowerCase().replace(" ", ".")
                + dto.getPhone().substring(dto.getPhone().length() - 2);
        String rawPassword = dto.getFacultyName().substring(0, 2)
                + "@" + dto.getPhone().substring(dto.getPhone().length() - 4);

        // Handle username collision
        if (userRepo.existsByUsername(username)) {
            username = username + (int)(Math.random() * 90 + 10);
        }

        // 3. Save User
        User user = new User();
        user.setUsername(username);
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(rawPassword));
        user.setRole(Role.FACULTY);
        user = userRepo.save(user);

        // 4. Save FacultyProfile
        FacultyProfile faculty = new FacultyProfile();
        if (dto.getClassId() != null) {
            ClassesMaster classMaster = classesMasterRepo.findById(dto.getClassId())
                    .orElseThrow(() -> new RuntimeException("Class not found"));
            faculty.setClassMaster(classMaster);
        }
        faculty.setUser(user);
        faculty.setFacultyName(dto.getFacultyName());
        faculty.setDepartment(dto.getDepartment());
        faculty.setPhone(dto.getPhone());  // ← ADD THIS LINE
        facultyRepo.save(faculty);

        // 5. Return credentials
            Map<String, Object> result = new LinkedHashMap<>();
        result.put("facultyId", faculty.getFacultyId());
        result.put("username", username);
        result.put("password", rawPassword);
        result.put("department", dto.getDepartment());

        return ResponseDTO.success("Faculty created successfully", result);
    }

    @Transactional
    public ResponseDTO updateFaculty(Long facultyId, FacultyDTO dto) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new RuntimeException("Faculty not found"));
        if (dto.getClassId() != null) {
            ClassesMaster classMaster = classesMasterRepo.findById(dto.getClassId())
                    .orElseThrow(() -> new RuntimeException("Class not found"));
            faculty.setClassMaster(classMaster);
        }
        faculty.setFacultyName(dto.getFacultyName());
        faculty.setDepartment(dto.getDepartment());
        faculty.setPhone(dto.getPhone());

        if (dto.getEmail() != null) {
            faculty.getUser().setEmail(dto.getEmail());
        }

        facultyRepo.save(faculty);
        return ResponseDTO.success("Faculty updated successfully", faculty);
    }

    public ResponseDTO toggleFacultyStatus(Long facultyId) {
        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new RuntimeException("Faculty not found"));
        User user = faculty.getUser();
        user.setActive(!user.getActive());
        facultyRepo.save(faculty);
        return ResponseDTO.success("Faculty status toggled", null);
    }
}
