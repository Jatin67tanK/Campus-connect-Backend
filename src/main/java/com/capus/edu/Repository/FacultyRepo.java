package com.capus.edu.Repository;

import com.capus.edu.Model.FacultyProfile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacultyRepo extends JpaRepository<FacultyProfile,Long> {
}
