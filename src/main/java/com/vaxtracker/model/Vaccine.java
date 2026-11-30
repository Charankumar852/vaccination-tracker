package com.vaxtracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vaccines")
@Getter @Setter @NoArgsConstructor
public class Vaccine {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(nullable = false)
    private int totalDoses;

    /** Days between one dose and the next. 0 means no follow-up dose is scheduled automatically. */
    @Column(nullable = false)
    private int intervalDays;
}
