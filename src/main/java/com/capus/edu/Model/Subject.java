package com.capus.edu.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "subjects")
public class Subject {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long subjectId; // [cite: 95]

    private String subjectName; // [cite: 98]

    @ManyToOne
    @JoinColumn(name = "faculty_id")
    private FacultyProfile faculty; // Faculty responsible for the subject [cite: 106]

    @ManyToOne
    @JoinColumn(name = "class_id")
    private ClassesMaster classMaster; // [cite: 302]

    public Subject() {
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public FacultyProfile getFaculty() {
        return faculty;
    }

    public void setFaculty(FacultyProfile faculty) {
        this.faculty = faculty;
    }

    public ClassesMaster getClassMaster() {
        return classMaster;
    }

    public void setClassMaster(ClassesMaster classMaster) {
        this.classMaster = classMaster;
    }
}