package com.capus.edu.DTO;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClassesMasterDTO {
    private Long classId;
    private Long courseId;
    private Integer semester;
    private String section;
    private Integer maxCapacity;
}