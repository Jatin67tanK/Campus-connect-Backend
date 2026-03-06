package com.capus.edu.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "tblclasses")
public class ClassesMaster {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    @Column(name = "class_id")
    private Long classId;

    private String section;
    private Integer semester;

    @Column(name = "maxCapacity")  // ← exact DB column name
    private Integer maxCapacity;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @OneToMany(mappedBy = "classMaster")
    @JsonIgnore // <--- Add this line
    private List<Subject> subjects;

    public ClassesMaster() {}

    public Long getClassId() { return classId; }
    public void setClassId(Long classId) { this.classId = classId; }

    public String getSection() { return section; }
    public void setSection(String section) { this.section = section; }

    public Integer getSemester() { return semester; }
    public void setSemester(Integer semester) { this.semester = semester; }

    public Integer getMaxCapacity() { return maxCapacity; }
    public void setMaxCapacity(Integer maxCapacity) { this.maxCapacity = maxCapacity; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }
}