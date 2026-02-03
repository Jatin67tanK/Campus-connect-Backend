package com.capus.edu.DTO;

import com.capus.edu.Model.AttendanceStatus;

import java.time.LocalDate;

public class AttendanceDTO {

    private String subjectName;
    private LocalDate date;
    private AttendanceStatus status;

    public AttendanceDTO() {}

    public AttendanceDTO(String subjectName, LocalDate date, AttendanceStatus status) {
        this.subjectName = subjectName;
        this.date = date;
        this.status = status;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }
}
