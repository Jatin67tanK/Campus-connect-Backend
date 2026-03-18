package com.capus.edu.DTO;//package com.capus.edu.DTO;
//
//import lombok.*;
//import java.time.LocalDate;
//
//@Getter
//@Setter
//@AllArgsConstructor
//@NoArgsConstructor
//public class AssignmentDTO {
//    private Long assignmentId;
//    private String assignmentTitle;
//    private String description;
//    private String filePath;
//    private LocalDate dueDate;
//    private Long subjectId;
//    private String subjectName;
//    private String className;
//    private String uploadedByName;
//}

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class AssignmentDTO {
    private Long assignmentId;
    private String title;
    private String description;
    private String filePath;
    private LocalDate dueDate;
    private Long subjectId;
    private String subjectName;
    private String className;   // For the "Course Sem X" logic
    private String facultyName;
}