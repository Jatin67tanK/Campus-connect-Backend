package com.capus.edu.DTO;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DashboardStatsDTO {
    private long totalStudents;
    private long totalFaculty;
    private long totalAdmins;
    private Map<String, Long> feeStatusCounts;
    private long unreadFeedback;


}