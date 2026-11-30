package com.vaxtracker.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

/**
 * A reminder generated for an upcoming dose. The unique constraint guarantees the same
 * dose / due date is never reminded twice, even if two app instances run the job at once.
 */
@Entity
@Table(name = "reminders", uniqueConstraints =
        @UniqueConstraint(name = "uk_reminder_dose_due", columnNames = {"patient_id", "vaccine_id", "dose_number", "due_date"}))
@Getter @Setter @NoArgsConstructor
public class Reminder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "patient_id", nullable = false)
    private User patient;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vaccine_id", nullable = false)
    private Vaccine vaccine;

    /** The dose that is due (last recorded dose + 1). */
    @Column(name = "dose_number", nullable = false)
    private int doseNumber;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(nullable = false)
    private boolean emailSent = false;

    @Column(nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
