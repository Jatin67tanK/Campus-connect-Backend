package com.capus.edu.Repository;

import com.capus.edu.Model.FacultyProfile;
import com.capus.edu.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FacultyProfileRepo extends JpaRepository<FacultyProfile,Long> {
    boolean existsByPhone(String phone);
    Optional<FacultyProfile> findByUser(User user);
}
