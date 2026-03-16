package com.capus.edu.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubjectDTO {
    private Long subjectId;
    private String subjectName;
    private Long classId;        // Direct class assignment
    private Long courseId;       // For filtering/display
    private String semester;     // For filtering/display
    private Long facultyId;      // Faculty assignment
    private Boolean active;      // Status
}