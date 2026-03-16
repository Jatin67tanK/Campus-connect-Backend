package com.capus.edu.DTO;

import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentDTO {
    private Long assignmentId;
    private String assignmentTitle;
    private String description;
    private String filePath;
    private LocalDate dueDate;
    private Long subjectId;
    private String subjectName;
    private String className;
    private String uploadedByName;
}