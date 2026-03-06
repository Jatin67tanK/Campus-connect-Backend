package com.capus.edu.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    @Column(name = "faculty_id")
    private Long facultyId;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String phone;

    @Column(name = "faculty_name")
    private String facultyName;

    private String department;

    @OneToMany(mappedBy = "faculty")
    @JsonIgnore // <--- Add this line
    private List<Subject> subjects;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private ClassesMaster classMaster;
}