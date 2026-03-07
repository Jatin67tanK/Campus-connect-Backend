package com.capus.edu.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class AssignmentDTO {
    private Long assignmentId;
    private String assignmentTitle;
    private String filePath;
    private String subjectName;

}
