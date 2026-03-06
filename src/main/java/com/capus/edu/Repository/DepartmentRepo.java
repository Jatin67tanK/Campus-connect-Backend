package com.capus.edu.Repository;

import com.capus.edu.Model.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepo extends JpaRepository<Department, Long> {
    boolean existsByDepartmentName(String departmentName);
}
