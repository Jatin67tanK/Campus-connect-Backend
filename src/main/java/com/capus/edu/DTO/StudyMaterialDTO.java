package com.capus.edu.DTO;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudyMaterialDTO {
    private Long materialId;
    private String materialTitle;
    private String description;
    private String filePath;
    private Long subjectId;
    private String subjectName;
    private String className;
    private String uploadedByName;
    private LocalDateTime uploadedAt;
}