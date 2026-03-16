package com.capus.edu.DTO;

import com.capus.edu.Model.AttendanceStatus;
import lombok.*;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceMarkDTO {
    private Long subjectId;
    private LocalDate date;
    private List<StudentAttendanceDTO> students;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class StudentAttendanceDTO {
        private Long studentId;
        private AttendanceStatus status;
    }
}