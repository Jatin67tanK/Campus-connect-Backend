package com.capus.edu.Model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.List;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tblclasses")
public class ClassesMaster {

    @Id
    @GeneratedValue(strategy =  GenerationType.IDENTITY)
    @Column(name = "class_id")
    private Long classId;

    private String section;
    private Integer semester;

    @Column(name = "max_capacity")  // ← exact DB column name
    private Integer maxCapacity;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    @JsonIgnoreProperties({"department"})
    private Course course;

    @OneToMany(mappedBy = "classMaster")
    @JsonIgnore // <--- Add this line
    private List<Subject> subjects;


}