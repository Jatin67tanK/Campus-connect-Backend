package com.capus.edu.Service;

import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.DTO.SubjectDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SubjectService {

    @Autowired SubjectRepo subjectRepo;
    @Autowired ClassesMasterRepo classMasterRepo;
    @Autowired FacultyProfileRepo facultyRepo;

    // Inside your Service or a DTO Mapper
    public ResponseDTO getAllSubjects() {
        List<Subject> subjects = subjectRepo.findAll();

        List<Map<String, Object>> response = subjects.stream().map(s -> {
            Map<String, Object> map = new HashMap<>();
            map.put("subjectId", s.getSubjectId());
            map.put("subjectName", s.getSubjectName());

            // Safe boolean check
            map.put("active", s.getActive() != null ? s.getActive() : true);

            // Safe extraction from ClassMaster -> Course
            if (s.getClassMaster() != null && s.getClassMaster().getCourse() != null) {
                map.put("courseName", s.getClassMaster().getCourse().getCourseName());
                map.put("semester", s.getClassMaster().getSemester() != null ?
                        s.getClassMaster().getSemester() + "th" : "—");
            } else {
                map.put("courseName", "—");
                map.put("semester", "—");
            }

            // Safe Faculty Name extraction
            map.put("facultyName", (s.getFaculty() != null) ? s.getFaculty().getFacultyName() : "Unassigned");

            return map;
        }).collect(Collectors.toList());

        return ResponseDTO.success("Subjects fetched", response);
    }

    @Transactional
    public ResponseDTO createSubject(SubjectDTO dto) {
        if (dto.getSubjectName() == null || dto.getSubjectName().trim().isEmpty()) {
            return ResponseDTO.error("Subject name is required", null);
        }
        if (dto.getCourseId() == null) {
            return ResponseDTO.error("Course is required", null);
        }
        if (dto.getSemester() == null || dto.getSemester().trim().isEmpty()) {
            return ResponseDTO.error("Semester is required", null);
        }

        // Find class by course + semester
        List<ClassesMaster> classes = classMasterRepo
                .findByCourse_CourseIdAndSemester(
                        dto.getCourseId(),
                        Integer.parseInt(dto.getSemester().replace("st","").replace("nd","").replace("rd","").replace("th","").trim())
                );

        if (classes.isEmpty()) {
            return ResponseDTO.error("No class found for selected course and semester", null);
        }

        ClassesMaster classMaster = classes.get(0);

        Subject subject = new Subject();
        subject.setSubjectName(dto.getSubjectName());
        subject.setClassMaster(classMaster);

        if (dto.getFacultyId() != null) {
            FacultyProfile faculty = facultyRepo.findById(dto.getFacultyId())
                    .orElseThrow(() -> new RuntimeException("Faculty not found"));
            subject.setFaculty(faculty);
        }

        subjectRepo.save(subject);
        return ResponseDTO.success("Subject created successfully", subject);
    }

    @Transactional
    public ResponseDTO updateSubject(Long subjectId, SubjectDTO dto) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new RuntimeException("Subject not found"));

        if (dto.getSubjectName() != null) {
            subject.setSubjectName(dto.getSubjectName());
        }

        if (dto.getCourseId() != null && dto.getSemester() != null) {
            List<ClassesMaster> classes = classMasterRepo
                    .findByCourse_CourseIdAndSemester(
                            dto.getCourseId(),
                            Integer.parseInt(dto.getSemester().replace("st","").replace("nd","").replace("rd","").replace("th","").trim())
                    );
            if (!classes.isEmpty()) {
                subject.setClassMaster(classes.get(0));
            }
        }

        if (dto.getFacultyId() != null) {
            FacultyProfile faculty = facultyRepo.findById(dto.getFacultyId())
                    .orElseThrow(() -> new RuntimeException("Faculty not found"));
            subject.setFaculty(faculty);
        }

        subjectRepo.save(subject);
        return ResponseDTO.success("Subject updated successfully", subject);
    }

    public ResponseDTO toggleSubjectStatus(Long id) {
            Subject subject = subjectRepo.findById(id)
                    .orElseThrow(() -> new NotFoundException("Subject not found"));
            subject.setActive(!subject.isActive()); // Flips the boolean
            subjectRepo.save(subject);
            return ResponseDTO.success("Status updated to " + (subject.isActive() ? "Active" : "Inactive"), null);
    }
}