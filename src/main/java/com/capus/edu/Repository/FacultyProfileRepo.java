package com.capus.edu.Repository;

import com.capus.edu.Model.FacultyProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FacultyProfileRepo extends JpaRepository<FacultyProfile,Long> {
    boolean existsByPhone(String phone);
}
