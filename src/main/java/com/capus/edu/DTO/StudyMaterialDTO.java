package com.capus.edu.DTO;

public class StudyMaterialDTO {
    private Long materialId;
    private String materialTitle;
    private String filePath;
    private String subjectName;

    public StudyMaterialDTO(Long materialId, String materialTitle, String filePath, String subjectName) {
        this.materialId = materialId;
        this.materialTitle = materialTitle;
        this.filePath = filePath;
        this.subjectName = subjectName;
    }

    public StudyMaterialDTO() {

    }

    // Getters & Setters
    public Long getMaterialId() { return materialId; }
    public void setMaterialId(Long materialId) { this.materialId = materialId; }

    public String getMaterialTitle() { return materialTitle; }
    public void setMaterialTitle(String materialTitle) { this.materialTitle = materialTitle; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getSubjectName() { return subjectName; }
    public void setSubjectName(String subjectName) { this.subjectName = subjectName; }
}
