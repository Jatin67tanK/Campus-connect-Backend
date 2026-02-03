package com.capus.edu.DTO;

import java.util.Map;

public class DashboardStatsDTO {
    private long totalStudents;
    private long totalFaculty;
    private long totalAdmins;
    private Map<String, Long> feeStatusCounts;
    private long unreadFeedback;

    // Getters and Setters
    public long getTotalStudents() { return totalStudents; }
    public void setTotalStudents(long totalStudents) { this.totalStudents = totalStudents; }
    public long getTotalFaculty() { return totalFaculty; }
    public void setTotalFaculty(long totalFaculty) { this.totalFaculty = totalFaculty; }
    public long getTotalAdmins() { return totalAdmins; }
    public void setTotalAdmins(long totalAdmins) { this.totalAdmins = totalAdmins; }
    public Map<String, Long> getFeeStatusCounts() { return feeStatusCounts; }
    public void setFeeStatusCounts(Map<String, Long> feeStatusCounts) { this.feeStatusCounts = feeStatusCounts; }
    public long getUnreadFeedback() { return unreadFeedback; }
    public void setUnreadFeedback(long unreadFeedback) { this.unreadFeedback = unreadFeedback; }
}