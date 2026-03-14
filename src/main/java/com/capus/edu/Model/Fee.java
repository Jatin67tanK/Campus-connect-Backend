package com.capus.edu.Model;

import jakarta.persistence.*;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@Entity
@NoArgsConstructor
@Table(name = "fees")
public class Fee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long feeId; // [cite: 208]

    @ManyToOne
    @JoinColumn(name = "student_id")
    private StudentProfile student; // [cite: 211]

    private Double feeAmount; // [cite: 212]
    // CHANGE: Use the Enum instead of String
    @Enumerated(EnumType.STRING)
    private FeeStatus feeStatus;
    private String transactionType;




}