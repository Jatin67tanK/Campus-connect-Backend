package com.capus.edu.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StudentDTO {
    // Basic Info (Input & Output)
    private String firstName;
    private String lastName;
    private String fatherName;
    private String motherName;
    private String email;
    private String phone;
    private String address;

    // Creation Info (Input only)
    private Long classId;

    // Profile Info (Output only - used in getStudentProfile)
    private Long studentId;
    private Integer rollNo;
    private Boolean active;
    private String username;
    private String course;
    private Integer semester;
    private String section;
}