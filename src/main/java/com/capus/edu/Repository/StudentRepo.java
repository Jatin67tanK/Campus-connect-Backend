package com.capus.edu.Repository;

import com.capus.edu.Model.ClassesMaster;
import com.capus.edu.Model.StudentProfile;
import com.capus.edu.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepo extends JpaRepository<StudentProfile, Long> {

    // Count students in a specific class (for roll no generation + capacity check)
    long countByClassMaster(ClassesMaster classMaster);

    // Fetch only active students
    List<StudentProfile> findByActiveTrue();

    // Fetch by class + active status
    List<StudentProfile> findByClassMasterAndActive(ClassesMaster classMaster, Boolean active);

    // Unique checks
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);

    // Unique checks excluding self (for edit)
    boolean existsByEmailAndStudentIdNot(String email, Long studentId);
    boolean existsByPhoneAndStudentIdNot(String phone, Long studentId);

    Optional<StudentProfile> findByUser(User user);

    List<StudentProfile> findByClassMaster(ClassesMaster classMaster);
}