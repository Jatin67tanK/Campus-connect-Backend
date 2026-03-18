package com.capus.edu.DTO;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class MaterialDTO {
    private Long materialId;
    private String title;
    private String filePath;
    private String subjectName;
    private String facultyName;
    private LocalDateTime uploadedAt;
}