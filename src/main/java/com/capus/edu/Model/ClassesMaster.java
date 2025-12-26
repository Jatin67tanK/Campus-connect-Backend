package com.capus.edu.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "tblclasses")
public class ClassesMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long classId;  // corrected spelling

    private String course; // e.g., BCA
    private Integer semester; // e.g., 6
    private String section; // e.g., A, B, C

    public ClassesMaster() {}

    public Long getClassId() {
        return classId;
    }

    public void setClassId(Long classId) {
        this.classId = classId;
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public Integer getSemester() {
        return semester;
    }

    public void setSemester(Integer semester) {
        this.semester = semester;
    }

    public String getSection() {
        return section;
    }

    public void setSection(String section) {
        this.section = section;
    }
}
