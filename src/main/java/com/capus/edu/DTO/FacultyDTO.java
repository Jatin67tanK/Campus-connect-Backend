package com.capus.edu.DTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FacultyDTO {
    private Long facultyId;
    private String facultyName;
    private String department;
    private String email;
    private String phone;
    private List<Long> classIds;

}