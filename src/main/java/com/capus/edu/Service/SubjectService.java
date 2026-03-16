package com.capus.edu.Service;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.SubjectDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class SubjectService {

    @Autowired SubjectRepo subjectRepo;
    @Autowired ClassesMasterRepo classMasterRepo;
    @Autowired FacultyProfileRepo facultyRepo;
    @Autowired CourseRepo courseRepo;

    // ══════════════════════════════════════════════════════════════════════
    // GET ALL SUBJECTS
    // ══════════════════════════════════════════════════════════════════════
    public ResponseDTO getAllSubjects() {
        List<Subject> subjects = subjectRepo.findAll();
        List<Map<String, Object>> response = subjects.stream()
                .map(this::mapSubjectToResponse)
                .collect(Collectors.toList());
        return ResponseDTO.success("Subjects fetched", response);
    }

    // ══════════════════════════════════════════════════════════════════════
    // GET SUBJECTS BY CLASS ID
    // ══════════════════════════════════════════════════════════════════════
    public ResponseDTO getSubjectsByClass(Long classId) {
        ClassesMaster classMaster = classMasterRepo.findById(classId)
                .orElseThrow(() -> new NotFoundException("Class not found"));

        List<Subject> subjects = subjectRepo.findByClassMaster_ClassId(classId);
        List<Map<String, Object>> response = subjects.stream()
                .map(this::mapSubjectToResponse)
                .collect(Collectors.toList());

        return ResponseDTO.success("Subjects fetched for class", response);
    }

    // ══════════════════════════════════════════════════════════════════════
    // GET SUBJECTS BY COURSE ID
    // ══════════════════════════════════════════════════════════════════════
    public ResponseDTO getSubjectsByCourse(Long courseId) {
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new NotFoundException("Course not found"));

        List<ClassesMaster> classes = classMasterRepo.findByCourse_CourseId(courseId);
        List<Subject> subjects = new ArrayList<>();

        for (ClassesMaster cls : classes) {
            subjects.addAll(subjectRepo.findByClassMaster_ClassId(cls.getClassId()));
        }

        List<Map<String, Object>> response = subjects.stream()
                .map(this::mapSubjectToResponse)
                .collect(Collectors.toList());

        return ResponseDTO.success("Subjects fetched for course", response);
    }

    // ══════════════════════════════════════════════════════════════════════
    // CREATE SUBJECT
    // ══════════════════════════════════════════════════════════════════════
    @Transactional
    public ResponseDTO createSubject(SubjectDTO dto) {
        // Validation
        if (dto.getSubjectName() == null || dto.getSubjectName().trim().isEmpty()) {
            return ResponseDTO.error("Subject name is required", null);
        }
        if (dto.getClassId() == null) {
            return ResponseDTO.error("Class selection is required", null);
        }

        // Find class
        ClassesMaster classMaster = classMasterRepo.findById(dto.getClassId())
                .orElseThrow(() -> new NotFoundException("Class not found with ID: " + dto.getClassId()));

        // Check duplicate subject in same class
        List<Subject> existing = subjectRepo.findByClassMaster_ClassId(dto.getClassId());
        boolean duplicate = existing.stream()
                .anyMatch(s -> s.getSubjectName().equalsIgnoreCase(dto.getSubjectName()));

        if (duplicate) {
            return ResponseDTO.error(
                    "Subject '" + dto.getSubjectName() + "' already exists in " +
                            classMaster.getCourse().getCourseName() + " Sem " + classMaster.getSemester(),
                    null
            );
        }

        // Create subject
        Subject subject = new Subject();
        subject.setSubjectName(dto.getSubjectName());
        subject.setClassMaster(classMaster);
        subject.setActive(true);

        // Assign faculty if provided
        if (dto.getFacultyId() != null) {
            FacultyProfile faculty = facultyRepo.findById(dto.getFacultyId())
                    .orElseThrow(() -> new NotFoundException("Faculty not found"));

            // Verify faculty is assigned to this class
            boolean isAssigned = faculty.getAssignedClasses().stream()
                    .anyMatch(c -> c.getClassId().equals(dto.getClassId()));

            if (!isAssigned) {
                return ResponseDTO.error(
                        "Faculty is not assigned to this class. Please assign faculty to the class first.",
                        null
                );
            }

            subject.setFaculty(faculty);
        }

        subjectRepo.save(subject);
        return ResponseDTO.success("Subject created successfully", mapSubjectToResponse(subject));
    }

    // ══════════════════════════════════════════════════════════════════════
    // UPDATE SUBJECT
    // ══════════════════════════════════════════════════════════════════════
    @Transactional
    public ResponseDTO updateSubject(Long subjectId, SubjectDTO dto) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        // Update name if provided
        if (dto.getSubjectName() != null && !dto.getSubjectName().trim().isEmpty()) {
            // Check duplicate excluding self
            if (!subject.getSubjectName().equalsIgnoreCase(dto.getSubjectName())) {
                List<Subject> existing = subjectRepo.findByClassMaster_ClassId(
                        subject.getClassMaster().getClassId()
                );
                boolean duplicate = existing.stream()
                        .filter(s -> !s.getSubjectId().equals(subjectId))
                        .anyMatch(s -> s.getSubjectName().equalsIgnoreCase(dto.getSubjectName()));

                if (duplicate) {
                    return ResponseDTO.error("Subject name already exists in this class", null);
                }
            }
            subject.setSubjectName(dto.getSubjectName());
        }

        // Update class if provided
        if (dto.getClassId() != null) {
            ClassesMaster newClass = classMasterRepo.findById(dto.getClassId())
                    .orElseThrow(() -> new NotFoundException("Class not found"));
            subject.setClassMaster(newClass);
        }

        // Update faculty if provided
        if (dto.getFacultyId() != null) {
            FacultyProfile faculty = facultyRepo.findById(dto.getFacultyId())
                    .orElseThrow(() -> new NotFoundException("Faculty not found"));

            // Verify faculty is assigned to the subject's class
            boolean isAssigned = faculty.getAssignedClasses().stream()
                    .anyMatch(c -> c.getClassId().equals(subject.getClassMaster().getClassId()));

            if (!isAssigned) {
                return ResponseDTO.error(
                        "Faculty is not assigned to this class",
                        null
                );
            }

            subject.setFaculty(faculty);
        }

        subjectRepo.save(subject);
        return ResponseDTO.success("Subject updated successfully", mapSubjectToResponse(subject));
    }

    // ══════════════════════════════════════════════════════════════════════
    // TOGGLE SUBJECT STATUS
    // ══════════════════════════════════════════════════════════════════════
    @Transactional
    public ResponseDTO toggleSubjectStatus(Long id) {
        Subject subject = subjectRepo.findById(id)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        subject.setActive(!subject.isActive());
        subjectRepo.save(subject);

        return ResponseDTO.success(
                "Subject " + (subject.isActive() ? "activated" : "deactivated"),
                mapSubjectToResponse(subject)
        );
    }

    // ══════════════════════════════════════════════════════════════════════
    // ASSIGN FACULTY TO SUBJECT
    // ══════════════════════════════════════════════════════════════════════
    @Transactional
    public ResponseDTO assignFaculty(Long subjectId, Long facultyId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        FacultyProfile faculty = facultyRepo.findById(facultyId)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        // Verify faculty is assigned to this class
        boolean isAssigned = faculty.getAssignedClasses().stream()
                .anyMatch(c -> c.getClassId().equals(subject.getClassMaster().getClassId()));

        if (!isAssigned) {
            return ResponseDTO.error(
                    "Faculty " + faculty.getFacultyName() + " is not assigned to this class",
                    null
            );
        }

        subject.setFaculty(faculty);
        subjectRepo.save(subject);

        return ResponseDTO.success(
                "Faculty assigned successfully",
                mapSubjectToResponse(subject)
        );
    }

    // ══════════════════════════════════════════════════════════════════════
    // UNASSIGN FACULTY FROM SUBJECT
    // ══════════════════════════════════════════════════════════════════════
    @Transactional
    public ResponseDTO unassignFaculty(Long subjectId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        subject.setFaculty(null);
        subjectRepo.save(subject);

        return ResponseDTO.success("Faculty unassigned successfully", mapSubjectToResponse(subject));
    }

    // ══════════════════════════════════════════════════════════════════════
    // DELETE SUBJECT
    // ══════════════════════════════════════════════════════════════════════
    @Transactional
    public ResponseDTO deleteSubject(Long subjectId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        subjectRepo.delete(subject);
        return ResponseDTO.success("Subject deleted successfully", null);
    }

    // ══════════════════════════════════════════════════════════════════════
    // GET AVAILABLE FACULTY FOR SUBJECT (based on class assignment)
    // ══════════════════════════════════════════════════════════════════════
    public ResponseDTO getAvailableFacultyForSubject(Long subjectId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        Long classId = subject.getClassMaster().getClassId();

        // Get all faculty assigned to this class
        List<FacultyProfile> allFaculty = facultyRepo.findAll();
        List<FacultyProfile> availableFaculty = allFaculty.stream()
                .filter(f -> f.getAssignedClasses().stream()
                        .anyMatch(c -> c.getClassId().equals(classId)))
                .collect(Collectors.toList());

        List<Map<String, Object>> response = availableFaculty.stream()
                .map(f -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("facultyId", f.getFacultyId());
                    map.put("facultyName", f.getFacultyName());
                    map.put("department", f.getDepartment());
                    map.put("isAssigned", subject.getFaculty() != null &&
                            subject.getFaculty().getFacultyId().equals(f.getFacultyId()));
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseDTO.success("Available faculty fetched", response);
    }

    // ══════════════════════════════════════════════════════════════════════
    // HELPER: Map Subject to Response
    // ══════════════════════════════════════════════════════════════════════
    private Map<String, Object> mapSubjectToResponse(Subject s) {
        Map<String, Object> map = new HashMap<>();
        map.put("subjectId", s.getSubjectId());
        map.put("subjectName", s.getSubjectName());
        map.put("active", s.getActive() != null ? s.getActive() : true);

        if (s.getClassMaster() != null) {
            map.put("classId", s.getClassMaster().getClassId());
            map.put("semester", s.getClassMaster().getSemester());
            map.put("section", s.getClassMaster().getSection());

            if (s.getClassMaster().getCourse() != null) {
                map.put("courseId", s.getClassMaster().getCourse().getCourseId());
                map.put("courseName", s.getClassMaster().getCourse().getCourseName());
                map.put("feeAmount", s.getClassMaster().getCourse().getFeeAmount());

                if (s.getClassMaster().getCourse().getDepartment() != null) {
                    map.put("departmentId", s.getClassMaster().getCourse().getDepartment().getDepartmentId());
                    map.put("departmentName", s.getClassMaster().getCourse().getDepartment().getDepartmentName());
                }
            }
        }

        if (s.getFaculty() != null) {
            map.put("facultyId", s.getFaculty().getFacultyId());
            map.put("facultyName", s.getFaculty().getFacultyName());
        } else {
            map.put("facultyId", null);
            map.put("facultyName", "Unassigned");
        }

        return map;
    }
}