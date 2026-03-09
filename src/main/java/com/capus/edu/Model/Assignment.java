package com.capus.edu.Model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@NoArgsConstructor
@Getter
@Setter
@Table(name = "assignments")
public class Assignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long assignmentId; // [cite: 141]

    @ManyToOne
    @JoinColumn(name = "subject_id")
    private Subject subject; // [cite: 143]

    private String assignmentTitle; // [cite: 145]
    private String filePath; // PDF location [cite: 147]

    @ManyToOne
    @JoinColumn(name = "uploaded_by")
    private FacultyProfile uploadedBy; // [cite: 149]
}
