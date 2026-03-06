package com.capus.edu.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SubjectDTO {
    private Long subjectId;
    private String subjectName;
    private String subjectCode;
    private Long courseId;
    private String semester;
    private Long facultyId;
}