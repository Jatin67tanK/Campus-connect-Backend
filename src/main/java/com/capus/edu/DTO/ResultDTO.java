package com.capus.edu.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResultDTO {
    private Long resultId;
    private String subjectName;
    private Long subjectCode;
    private String marks;
    private Integer semester;
}