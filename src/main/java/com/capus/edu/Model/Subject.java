package com.capus.edu.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "subjects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "subject_id")
    private Long subjectId;

    @Column(name = "subject_name")
    private String subjectName;

    @Column(name = "is_active", nullable = false)
    private Boolean active = true; // Use 'Boolean' (wrapper) instead of 'boolean' (primitive)

    @ManyToOne(fetch = FetchType.EAGER) // Add this
    @JoinColumn(name = "class_id")
    private ClassesMaster classMaster;

    @ManyToOne
    @JoinColumn(name = "faculty_id")
    private FacultyProfile faculty;


    public boolean isActive() {
        return this.active;
    }
}