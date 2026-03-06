package com.capus.edu.Model;

import jakarta.persistence.*;

@Entity
@Table(name = "fees")
public class Fee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long feeId; // [cite: 208]

    @ManyToOne
    @JoinColumn(name = "student_id")
    private StudentProfile student; // [cite: 211]

    private Double feeAmount; // [cite: 212]
    // ✅ CHANGE: Use the Enum instead of String
    @Enumerated(EnumType.STRING)
    private FeeStatus feeStatus;

    // ✅ Update your Getter and Setter
    public FeeStatus getFeeStatus() { return feeStatus; }
    public void setFeeStatus(FeeStatus feeStatus) { this.feeStatus = feeStatus; }

    public Fee() {
    }

    public Long getFeeId() {
        return feeId;
    }

    public void setFeeId(Long feeId) {
        this.feeId = feeId;
    }

    public StudentProfile getStudent() {
        return student;
    }

    public void setStudent(StudentProfile student) {
        this.student = student;
    }

    public Double getFeeAmount() {
        return feeAmount;
    }

    public void setFeeAmount(Double feeAmount) {
        this.feeAmount = feeAmount;
    }


}