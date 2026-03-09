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
@Table(name = "tbl_department")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long departmentId;  // maps to department_id

    @Column(nullable = false, unique = true)
    private String departmentName;  // maps to department_name

    @OneToOne
    @JoinColumn(name = "hod_id")
    private HodProfile hod;


}