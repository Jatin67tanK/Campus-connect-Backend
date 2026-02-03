package com.capus.edu.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class ClassesMasterDTO {

    @NotBlank(message = "Course is required")
    private String course;

    @NotNull(message = "Semester is required")
    private Integer semester;

    @NotBlank(message = "Section is required")
    private String section;

    public ClassesMasterDTO() {}

    public ClassesMasterDTO(String course, Integer semester, String section) {
        this.course = course;
        this.semester = semester;
        this.section = section;
    }

    // Getters & Setters
    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }
}
