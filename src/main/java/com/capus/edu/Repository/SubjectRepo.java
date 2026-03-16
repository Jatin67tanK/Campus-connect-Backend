package com.capus.edu.Repository;

import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubjectRepo extends JpaRepository<Subject, Long> {

    // Find subjects by faculty
    List<Subject> findByFaculty(FacultyProfile faculty);

    // Find subjects by class ID
    List<Subject> findByClassMaster_ClassId(Long classId);

    // Find subjects by course ID (through class master)
    List<Subject> findByClassMaster_Course_CourseId(Long courseId);

    // Find active subjects
    List<Subject> findByActiveTrue();

    // Find subjects by department (through class master -> course -> department)
    List<Subject> findByClassMaster_Course_Department_DepartmentId(Long departmentId);
}