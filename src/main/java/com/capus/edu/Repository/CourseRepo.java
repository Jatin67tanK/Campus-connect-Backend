package com.capus.edu.Repository;


import com.capus.edu.Model.Course;
import com.capus.edu.Model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepo extends JpaRepository<Course, Long> {
    boolean existsByCourseNameAndDepartment(String courseName, Department department);
    List<Course> findByDepartment(Department department);
    List<Course> findByDepartment_DepartmentId(Long departmentId);
}
