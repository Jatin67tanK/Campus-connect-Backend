package com.capus.edu.DTO;

public class AssignmentDTO {
    private Long assignmentId;
    private String assignmentTitle;
    private String filePath;
    private String subjectName;

    public AssignmentDTO(Long assignmentId, String assignmentTitle, String filePath, String subjectName) {
        this.assignmentId = assignmentId;
        this.assignmentTitle = assignmentTitle;
        this.filePath = filePath;
        this.subjectName = subjectName;
    }

    public AssignmentDTO() {

    }

    // Getters & Setters
    public Long getAssignmentId() { return assignmentId; }
    public void setAssignmentId(Long assignmentId) { this.assignmentId = assignmentId; }

    public String getAssignmentTitle() { return assignmentTitle; }
    public void setAssignmentTitle(String assignmentTitle) { this.assignmentTitle = assignmentTitle; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
}
