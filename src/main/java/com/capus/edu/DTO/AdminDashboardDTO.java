package com.capus.edu.DTO;


import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AdminDashboardDTO {

    private long totalStudents;
    private long totalFaculty;
    private long pendingFees;
    private long totalNotices;
}
