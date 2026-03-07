package com.capus.edu.DTO;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DepartmentDTO {

    @NotBlank(message = "Department name is required")
    private String departmentName;

    private Long hodId; // optional — assign HOD later


}
