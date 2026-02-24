package com.jobtracker.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "jobs", uniqueConstraints = @UniqueConstraint(columnNames = "link"))
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(nullable = false, length = 255)
    private String company;

    @Column(nullable = false, length = 255)
    private String location;

    @Column(nullable = false, unique = true, length = 1000)
    private String link;

    @Column(name = "received_time", nullable = false)
    private LocalDateTime receivedTime;

    @Column(nullable = false)
    private boolean applied;

    @Column(precision = 12, scale = 2)
    private BigDecimal salary;

    @Column(name = "ranking_score", nullable = false)
    private int rankingScore;
}
