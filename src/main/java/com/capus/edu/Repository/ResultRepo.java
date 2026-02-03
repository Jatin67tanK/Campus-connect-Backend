package com.capus.edu.Repository;

import com.capus.edu.Model.Result;
import com.capus.edu.Model.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ResultRepo extends JpaRepository<Result,Long> {
    Result findByStudent(StudentProfile student);
}
