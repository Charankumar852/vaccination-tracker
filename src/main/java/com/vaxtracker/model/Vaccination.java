package com.vaxtracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/** One administered dose of a vaccine for a patient. */
@Entity
@Table(name = "vaccinations", uniqueConstraints =
        @UniqueConstraint(name = "uk_patient_vaccine_dose", columnNames = {"patient_id", "vaccine_id", "dose_number"}))
@Getter @Setter @NoArgsConstructor
public class Vaccination {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vaccine_id", nullable = false)
    private Vaccine vaccine;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "administered_by_id")
    private User administeredBy;

    @Column(name = "dose_number", nullable = false)
    private int doseNumber;

    @Column(nullable = false)
    private LocalDate dateAdministered;

    /** Due date of the next dose. Only set on the latest recorded dose; null when the series is complete. */
    private LocalDate nextDueDate;

    @Column(length = 50)
    private String batchNumber;

    @Column(length = 500)
    private String notes;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
