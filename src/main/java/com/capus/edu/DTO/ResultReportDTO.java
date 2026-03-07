package com.capus.edu.DTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ResultReportDTO {
    private String roll;
    private String name;
    private String course;
    private String semester;
    private String status;


}