package com.capus.edu.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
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
    @JsonIgnoreProperties({"hod", "courses"})
    private Department department;

    @Column(nullable = false)
    private Double feeAmount = 0.0;
}