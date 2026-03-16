package com.capus.edu.DTO;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackDTO {
    private Long   feedbackId;   // used for responses
    private String type;         // "Feedback", "Suggestion", "Complaint"
    private String message;
    private java.time.LocalDateTime submittedAt;  // used for responses
}