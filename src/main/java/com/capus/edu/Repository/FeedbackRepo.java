package com.capus.edu.Repository;


import com.capus.edu.Model.FeedbackComplaint;
import com.capus.edu.Model.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface FeedbackRepo extends JpaRepository<FeedbackComplaint, Long> {
    List<FeedbackComplaint> findByStudent(StudentProfile student);
}

