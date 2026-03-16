package com.capus.edu.Model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "notices")
public class Notice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long noticeId;

    private String noticeTitle;

    @Column(length = 2000)
    private String noticeContent;

    @ManyToOne
    @JoinColumn(name = "posted_by")
    private User admin;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private String attachmentUrl;
    private String attachmentType;
    private String attachmentName;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}