package com.capus.edu.Repository;

import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.Course;
import com.capus.edu.Model.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClassesMasterRepo extends JpaRepository<ClassesMaster, Long> {

    // Prevent duplicate class (same course + sem + section)
    boolean existsByCourse_CourseIdAndSemesterAndSection(Long courseId, Integer semester, String section);

    // Get all classes for a given course
    List<ClassesMaster> findByCourse_CourseId(Long courseId);

    // Get all classes for a given department (via course)
    List<ClassesMaster> findByCourse_Department_DepartmentId(Long departmentId);

    List<ClassesMaster> findByCourse_CourseIdAndSemester(Long courseId, Integer semester);
}