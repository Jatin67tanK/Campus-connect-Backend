package com.capus.edu.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CourseDTO {

    @NotBlank(message = "Course name is required")
    private String courseName;

    @NotNull(message = "Department ID is required")
    private Long departmentId;


}