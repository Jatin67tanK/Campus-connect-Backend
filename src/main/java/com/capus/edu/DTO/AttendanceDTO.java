package com.capus.edu.DTO;

import com.capus.edu.Model.AttendanceStatus;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceDTO {
    private Long attendanceId;
    private Long studentId;
    private String studentName;
    private String enrollmentNumber;
    private Long subjectId;
    private String subjectName;
    private LocalDate attendanceDate;
    private AttendanceStatus attendanceStatus;
    private String markedByName;
}