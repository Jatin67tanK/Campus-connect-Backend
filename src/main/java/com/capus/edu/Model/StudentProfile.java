package com.capus.edu.Model;

import jakarta.persistence.*;

@Entity
@Table(
        name = "student_profile",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"class_id", "roll_no"})
        }
)
public class StudentProfile {

    @Id
    @Column(name = "student_id")
    private Long studentId;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "roll_no", nullable = false)
    private Integer rollNo;

    @Column(name = "first_name")
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "father_name")
    private String fatherName;

    @Column(name = "mother_name")
    private String motherName;

    @ManyToOne
    @JoinColumn(name = "class_id")
    private ClassesMaster classMaster;

    private String email;
    private String phone;
    private String address;

    @Column(name = "enrollment_no")
    private String enrollmentNo;

    @Column(name = "isactive")
    private Boolean active;

    // getters and setters for ALL fields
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
    public void setPhone(String phone) { this.phone = phone; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getEnrollmentNo() { return enrollmentNo; }
    public void setEnrollmentNo(String enrollmentNo) { this.enrollmentNo = enrollmentNo; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

    public StudentProfile() {}
}