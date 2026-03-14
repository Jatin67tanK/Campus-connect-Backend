package com.capus.edu.Service;

import com.capus.edu.DTO.FeedbackDTO;
import com.capus.edu.DTO.ResponseDTO;
import com.capus.edu.Exceptions.NotFoundException;
import com.capus.edu.Model.FeedbackComplaint;
import com.capus.edu.Model.StudentProfile;
import com.capus.edu.Repository.FeedbackRepo;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FeedBackService {

    private final FeedbackRepo feedbackRepo;

    // ── GET ALL ───────────────────────────────────────────────────────────
    public ResponseDTO getAllFeedbacks() {
        return ResponseDTO.success("Feedbacks fetched", feedbackRepo.findAll());
    }

    // ── MARK AS READ ──────────────────────────────────────────────────────
    public ResponseDTO markAsRead(Long feedbackId) {
        FeedbackComplaint feedback = feedbackRepo.findById(feedbackId)
                .orElseThrow(() -> new NotFoundException("Feedback not found"));

        feedback.setReadStatus("Read");
        feedbackRepo.save(feedback);
        return ResponseDTO.success("Marked as read", null);
    }

    // ── STUDENT SUBMITS FEEDBACK ──────────────────────────────────────────
    public ResponseDTO submitFeedback(Long studentId, FeedbackDTO dto, StudentProfile student) {
        FeedbackComplaint feedback = new FeedbackComplaint();
        feedback.setStudent(student);
        feedback.setType(dto.getType());
        feedback.setMessage(dto.getMessage());
        feedback.setReadStatus("Unread");
        feedbackRepo.save(feedback);
        return ResponseDTO.success("Feedback submitted successfully", null);
    }
}
