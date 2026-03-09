package com.capus.edu.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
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


}