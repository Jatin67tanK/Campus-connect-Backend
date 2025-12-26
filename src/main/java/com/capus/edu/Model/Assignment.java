package com.capus.edu.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "assignments")
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long assignmentId; // [cite: 141]

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject; // [cite: 143]

    private String assignmentTitle; // [cite: 145]
    private String filePath; // PDF location [cite: 147]

    @ManyToOne
    @JoinColumn(name = "uploaded_by")
    private FacultyProfile uploadedBy; // [cite: 149]

    public Assignment() {
    }

    public Long getAssignmentId() {
        return assignmentId;
    }

    public void setAssignmentId(Long assignmentId) {
        this.assignmentId = assignmentId;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }

    public String getAssignmentTitle() {
        return assignmentTitle;
    }

    public void setAssignmentTitle(String assignmentTitle) {
        this.assignmentTitle = assignmentTitle;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public FacultyProfile getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(FacultyProfile uploadedBy) {
        this.uploadedBy = uploadedBy;
    }
}
