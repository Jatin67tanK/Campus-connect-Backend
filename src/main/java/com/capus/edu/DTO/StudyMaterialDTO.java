package com.capus.edu.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class StudyMaterialDTO {
    private Long materialId;
    private String materialTitle;
    private String filePath;
    private String subjectName;


}
