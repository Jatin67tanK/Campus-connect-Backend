package com.capus.edu.DTO;

public class SubjectDTO {
    private Long subjectId;
    private String subjectName;
    private String className;

    public SubjectDTO(Long subjectId, String subjectName, String className) {
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.className = className;
    }

    // Getters & Setters
    public Long getSubjectId() { return subjectId; }
    public void setSubjectId(Long subjectId) { this.subjectId = subjectId; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }

    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
}
