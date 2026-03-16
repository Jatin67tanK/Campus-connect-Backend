package com.capus.edu.DTO;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AssignmentCreateDTO {
    private String assignmentTitle;
    private String description;
    private LocalDate dueDate;
    private Long subjectId;
    private MultipartFile file;
}