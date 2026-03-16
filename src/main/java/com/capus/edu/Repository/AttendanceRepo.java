package com.capus.edu.Repository;

import com.capus.edu.Model.Attendance;
import com.capus.edu.Model.StudentProfile;
import com.capus.edu.Model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepo extends JpaRepository<Attendance, Long> {
    List<Attendance> findByStudent(StudentProfile student);
    List<Attendance> findBySubjectAndAttendanceDate(Subject subject, LocalDate date);
    Optional<Attendance> findByStudentAndSubjectAndAttendanceDate(
            StudentProfile student, Subject subject, LocalDate date);
    List<Attendance> findBySubject(Subject subject);
}