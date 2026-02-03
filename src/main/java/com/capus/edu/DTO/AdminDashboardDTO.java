package com.capus.edu.DTO;


public class AdminDashboardDTO {

    private long totalStudents;
    private long totalFaculty;
    private long pendingFees;
    private long totalNotices;

    public AdminDashboardDTO(long totalStudents, long totalFaculty,
                             long pendingFees, long totalNotices) {
        this.totalStudents = totalStudents;
        this.totalFaculty = totalFaculty;
        this.pendingFees = pendingFees;
        this.totalNotices = totalNotices;
    }

    public long getTotalStudents() {
        return totalStudents;
    }

    public long getTotalFaculty() {
        return totalFaculty;
    }

    public long getPendingFees() {
        return pendingFees;
    }

    public long getTotalNotices() {
        return totalNotices;
    }
}
