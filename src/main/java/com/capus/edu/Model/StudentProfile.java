package com.capus.edu.Model;

import jakarta.persistence.*;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@RequiredArgsConstructor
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


}