package com.capus.edu.Repository;


import com.capus.edu.Model.Fee;
import com.capus.edu.Model.FeeStatus;
import com.capus.edu.Model.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeRepo extends JpaRepository<Fee, Long> {
    List<Fee> findByStudent(StudentProfile student);

    long countByFeeStatus(FeeStatus feeStatus);
}

