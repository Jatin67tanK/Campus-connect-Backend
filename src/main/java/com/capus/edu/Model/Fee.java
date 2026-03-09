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





}