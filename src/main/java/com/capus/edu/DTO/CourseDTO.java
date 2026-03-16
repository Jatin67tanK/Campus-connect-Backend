package com.capus.edu.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CourseDTO {
    private Long courseId;
    private String courseName;
    private Long departmentId;
    private Double feeAmount;    // ✅ Added fee support
}