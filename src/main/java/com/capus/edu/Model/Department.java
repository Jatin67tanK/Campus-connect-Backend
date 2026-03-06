package com.capus.edu.Model;

import jakarta.persistence.*;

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

    public Department() {}

    public Long getDepartmentId() { return departmentId; }
    public void setDepartmentId(Long departmentId) { this.departmentId = departmentId; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public HodProfile getHod() { return hod; }
    public void setHod(HodProfile hod) { this.hod = hod; }
}