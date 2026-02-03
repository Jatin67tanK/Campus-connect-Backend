package com.capus.edu.Repository;


import com.capus.edu.DTO.AssignmentDTO;
import com.capus.edu.Model.Assignment;
import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AssignmentRepo extends JpaRepository<Assignment, Long> {
    List<Assignment> findBySubjectIn(List<?> subjects);

    List<Assignment> findByUploadedBy(FacultyProfile faculty);
}

