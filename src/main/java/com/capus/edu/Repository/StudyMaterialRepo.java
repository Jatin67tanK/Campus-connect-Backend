package com.capus.edu.Repository;

import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.StudyMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudyMaterialRepo extends JpaRepository<StudyMaterial, Long> {

    // ✅ Corrected method: nested property
    List<StudyMaterial> findBySubject_SubjectId(Long subjectId);

    List<StudyMaterial> findByUploadedBy(FacultyProfile faculty);
}
