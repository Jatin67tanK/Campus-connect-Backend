package com.capus.edu.DTO;

public class ResultReportDTO {
    private String roll;
    private String name;
    private String course;
    private String semester;
    private String status;

    public ResultReportDTO(String roll, String name, String course, String semester, String status) {
        this.roll = roll;
        this.name = name;
        this.course = course;
        this.semester = semester;
        this.status = status;
    }

    // Getters
    public String getRoll() { return roll; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public String getSemester() { return semester; }
    public String getStatus() { return status; }
}