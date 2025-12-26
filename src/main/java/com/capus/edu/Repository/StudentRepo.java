package com.capus.edu.Repository;

import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentRepo extends JpaRepository<StudentProfile, Long> {

    long countByClassMaster(ClassesMaster classMaster);

    // Fetch all active students
    @Query("SELECT s FROM StudentProfile s WHERE s.active = true")
    List<StudentProfile> findByActiveTrue();

    // Fetch students by class and active status
    @Query("SELECT s FROM StudentProfile s WHERE s.classMaster = :classMaster AND s.active = :active")
    List<StudentProfile> findByClassMasterAndActive(@Param("classMaster") ClassesMaster classMaster, @Param("active") Boolean active);
}
