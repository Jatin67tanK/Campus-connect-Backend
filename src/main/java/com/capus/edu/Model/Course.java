package com.capus.edu.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "tbl_course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;  // maps to course_id

    @Column(nullable = false)
    private String courseName;  // maps to course_name

    @ManyToOne
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;
    public Course() {}

    public Long getCourseId() { return courseId; }
    public void setCourseId(Long courseId) { this.courseId = courseId; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
}