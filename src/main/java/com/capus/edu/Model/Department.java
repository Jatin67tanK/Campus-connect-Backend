package com.capus.edu.Model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tbl_department")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long departmentId;  // maps to department_id

    @Column(nullable = false, unique = true)
    private String departmentName;  // maps to department_name

    @OneToOne
    @JoinColumn(name = "hod_id")
    @JsonIgnoreProperties({"user", "department"})
    private HodProfile hod;


}