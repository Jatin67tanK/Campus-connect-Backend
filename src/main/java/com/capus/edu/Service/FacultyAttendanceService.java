package com.capus.edu.Service;

import com.capus.edu.DTO.AttendanceDTO;
import com.capus.edu.DTO.AttendanceMarkDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.*;
import com.capus.edu.Repository.*;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class FacultyAttendanceService {

    private final AttendanceRepo attendanceRepo;
    private final SubjectRepo subjectRepo;
    private final StudentRepo studentRepo;
    private final FacultyProfileRepo facultyRepo;
    private final UserRepo userRepo;

    // ── GET STUDENTS FOR A SUBJECT ─────────────────────────────────────
    public ResponseDTO getStudentsForSubject(Long subjectId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        ClassesMaster classMaster = subject.getClassMaster();
        List<StudentProfile> students = studentRepo.findByClassMaster(classMaster);

        List<Object> studentData = students.stream()
                .map(s -> {
                    var map = new java.util.HashMap<String, Object>();
                    map.put("studentId", s.getStudentId());
                    map.put("studentName", s.getFirstName()+" "+s.getLastName());
                    map.put("enrollmentNumber", s.getEnrollmentNo());
                    map.put("present", false); // default
                    return map;
                })
                .collect(Collectors.toList());

        return ResponseDTO.success("Students fetched", studentData);
    }

    // ── MARK ATTENDANCE (BULK) ─────────────────────────────────────────
    @Transactional
    public ResponseDTO markAttendance(String username, AttendanceMarkDTO dto) {
        User user = userRepo.findByUsername(username);
        FacultyProfile faculty = facultyRepo.findByUser(user)
                .orElseThrow(() -> new NotFoundException("Faculty not found"));

        Subject subject = subjectRepo.findById(dto.getSubjectId())
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        LocalDate date = dto.getDate() != null ? dto.getDate() : LocalDate.now();

        List<Attendance> savedRecords = new ArrayList<>();

        for (AttendanceMarkDTO.StudentAttendanceDTO studentDTO : dto.getStudents()) {
            StudentProfile student = studentRepo.findById(studentDTO.getStudentId())
                    .orElseThrow(() -> new NotFoundException("Student not found"));

            // Check if already marked
            var existing = attendanceRepo.findByStudentAndSubjectAndAttendanceDate(
                    student, subject, date);

            Attendance attendance;
            if (existing.isPresent()) {
                attendance = existing.get();
                attendance.setAttendanceStatus(studentDTO.getStatus());
            } else {
                attendance = new Attendance();
                attendance.setStudent(student);
                attendance.setSubject(subject);
                attendance.setAttendanceDate(date);
                attendance.setAttendanceStatus(studentDTO.getStatus());
                attendance.setMarkedBy(faculty);
            }

            savedRecords.add(attendanceRepo.save(attendance));
        }

        return ResponseDTO.success("Attendance marked successfully", savedRecords.size());
    }

    // ── GET ATTENDANCE FOR A DATE ──────────────────────────────────────
    public ResponseDTO getAttendanceByDate(Long subjectId, LocalDate date) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        LocalDate targetDate = date != null ? date : LocalDate.now();

        List<Attendance> records = attendanceRepo.findBySubjectAndAttendanceDate(
                subject, targetDate);

        List<AttendanceDTO> dtos = records.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseDTO.success("Attendance fetched", dtos);
    }

    // ── GET ALL ATTENDANCE FOR A SUBJECT ───────────────────────────────
    public ResponseDTO getAllAttendanceForSubject(Long subjectId) {
        Subject subject = subjectRepo.findById(subjectId)
                .orElseThrow(() -> new NotFoundException("Subject not found"));

        List<Attendance> records = attendanceRepo.findBySubject(subject);

        List<AttendanceDTO> dtos = records.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        return ResponseDTO.success("Attendance history fetched", dtos);
    }

    // ── HELPER: Convert to DTO ─────────────────────────────────────────
    private AttendanceDTO convertToDTO(Attendance a) {
        AttendanceDTO dto = new AttendanceDTO();
        dto.setAttendanceId(a.getAttendanceId());
        dto.setStudentId(a.getStudent().getStudentId());
        dto.setStudentName(a.getStudent().getFirstName());
        dto.setEnrollmentNumber(a.getStudent().getEnrollmentNo());
        dto.setSubjectId(a.getSubject().getSubjectId());
        dto.setSubjectName(a.getSubject().getSubjectName());
        dto.setAttendanceDate(a.getAttendanceDate());
        dto.setAttendanceStatus(a.getAttendanceStatus());
        dto.setMarkedByName(a.getMarkedBy() != null
                ? a.getMarkedBy().getFacultyName() : "N/A");
        return dto;
    }
}