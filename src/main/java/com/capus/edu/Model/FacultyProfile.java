package com.capus.edu.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "faculty_profile")
public class FacultyProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long facultyId; // [cite: 68]

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user; //

    private String facultyName; // [cite: 74]
    private String department; // [cite: 76]



    public FacultyProfile() {
    }

    public Long getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(Long facultyId) {
        this.facultyId = facultyId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }
}
