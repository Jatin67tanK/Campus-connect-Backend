package com.capus.edu.Model;


import jakarta.persistence.*;
import java.time.LocalDateTime;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "feedback_complaints")
public class FeedbackComplaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long feedbackId;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    private String type; // Feedback, Suggestion, Complaint

    @Column(length = 1000)
    private String message;

    private LocalDateTime submittedAt;

    @Column(nullable = false)
    private String readStatus = "Unread";  // "Read" or "Unread"

    @PrePersist
    protected void onCreate() {
        this.submittedAt = LocalDateTime.now();
        if (this.readStatus == null) this.readStatus = "Unread";
    }
}

