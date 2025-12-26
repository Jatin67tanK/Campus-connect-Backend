package com.capus.edu.Model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "student_profile",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"class_id", "rollNo"})
        }
)
public class StudentProfile {

    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long studentId; // UNIQUE

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private Integer rollNo; // SECTION-wise

    private String firstName;
    private String lastName;
    private String fatherName;
    private String motherName;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private ClassesMaster classMaster;

    private String email;
    private String phone;
    @Column(name = "isactive")
    private Boolean active;
    public StudentProfile() {}

    // Getters & Setters
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public Integer getRollNo() { return rollNo; }
    public void setRollNo(Integer rollNo) { this.rollNo = rollNo; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getFatherName() { return fatherName; }
    public void setFatherName(String fatherName) { this.fatherName = fatherName; }
    public String getMotherName() { return motherName; }
    public void setMotherName(String motherName) { this.motherName = motherName; }
    public ClassesMaster getClassMaster() { return classMaster; }
    public void setClassMaster(ClassesMaster classMaster) { this.classMaster = classMaster; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public void setPhone(String phone) { this.phone = phone; }
}
