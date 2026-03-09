package com.capus.edu.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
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

}