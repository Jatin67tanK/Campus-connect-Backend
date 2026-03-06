package com.capus.edu.DTO;

import jakarta.validation.constraints.NotBlank;

public class DepartmentDTO {

    @NotBlank(message = "Department name is required")
    private String departmentName;

    private Long hodId; // optional — assign HOD later

    public DepartmentDTO() {}

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public Long getHodId() { return hodId; }
    public void setHodId(Long hodId) { this.hodId = hodId; }
}
