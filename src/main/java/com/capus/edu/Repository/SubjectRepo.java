package com.capus.edu.Repository;

import com.capus.edu.DTO.SubjectDTO;
import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepo extends JpaRepository<Subject,Long> {
//    Optional<Object> findByAssignedFaculty(FacultyProfile faculty);

    List<Subject> findByFaculty(FacultyProfile faculty);


}
