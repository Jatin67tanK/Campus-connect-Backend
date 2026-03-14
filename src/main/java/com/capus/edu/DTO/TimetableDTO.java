package com.capus.edu.DTO;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TimetableDTO {
    private Long classId;
    private Long subjectId;
    private Long facultyId;
    private String day;
    private String timeSlot;
    private String room;
}
