package com.capus.edu.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class StudentDTO {
    private String firstName;
    private String lastName;
    private String fatherName;
    private String motherName;
    private String email;
    private String phone;
    private String address;  // ← add this
    private Long classId;
    // getters and setters
}