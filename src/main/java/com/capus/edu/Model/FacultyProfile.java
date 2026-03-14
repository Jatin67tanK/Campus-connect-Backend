package com.capus.edu.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "faculty_profile")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FacultyProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long facultyId;

    private String facultyName;
    private String department;
    private String phone;

    @OneToOne
    @JoinColumn(name = "user_id")
    @JsonIgnoreProperties({"password", "role"})
    private User user;

    // ── REPLACE single class_id with join table ────────────────────────
    @ManyToMany
    @JoinTable(
            name = "faculty_class",
            joinColumns = @JoinColumn(name = "faculty_id"),
            inverseJoinColumns = @JoinColumn(name = "class_id")
    )
    @JsonIgnoreProperties({"subjects", "students"})
    private List<ClassesMaster> assignedClasses = new ArrayList<>();
}