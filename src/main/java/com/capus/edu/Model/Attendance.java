package com.capus.edu.Model;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
@Entity
@Table(name = "attendance")
public class Attendance {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long attendanceId; // [cite: 118]

    @ManyToOne
    @JoinColumn(name = "student_id")
    private StudentProfile student; // [cite: 122]

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject; // [cite: 125]

    private LocalDate attendanceDate; // [cite: 131]
    private String attendanceStatus; // Present/Absent [cite: 133]


}
