package com.capus.edu.DTO;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudyMaterialCreateDTO {
    private String materialTitle;
    private String description;
    private Long subjectId;
    private MultipartFile file;
}