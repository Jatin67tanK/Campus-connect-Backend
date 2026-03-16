package com.capus.edu.Repository;


import com.capus.edu.Model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepo extends JpaRepository<Assignment, Long> {
    List<Assignment> findBySubjectIn(List<?> subjects);
//    List<StudyMaterial> findByUploadedBy(FacultyProfile faculty);
    List<Assignment> findBySubject(Subject subject);
//    List<StudyMaterial> findByUploadedByOrderByUploadedAtDesc(FacultyProfile faculty);

    long countBySubjectClassMaster(ClassesMaster cls);

    List<Assignment> findBySubjectClassMaster(ClassesMaster cls);

    List<Assignment> findByUploadedByOrderByCreatedAtDesc(FacultyProfile faculty);
}

