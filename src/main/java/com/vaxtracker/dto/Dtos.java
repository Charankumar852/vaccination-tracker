package com.vaxtracker.dto;

import com.vaxtracker.model.Role;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.time.LocalDate;

/** All request / response payloads, grouped in one place. */
public final class Dtos {
    private Dtos() {}

    // ---------- auth & users ----------
    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 72, message = "must be between 8 and 72 characters") String password,
            @Size(max = 20) String phone,
            LocalDate dateOfBirth) {}

    public record LoginRequest(@NotBlank String email, @NotBlank String password) {}

    public record CreateUserRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(min = 8, max = 72, message = "must be between 8 and 72 characters") String password,
            @Size(max = 20) String phone,
            LocalDate dateOfBirth,
            @NotNull Role role) {}

    public record SetEnabledRequest(@NotNull Boolean enabled) {}

    public record UserDto(Long id, String name, String email, String phone, LocalDate dateOfBirth,
                          Role role, boolean enabled, Instant createdAt) {}

    public record AuthResponse(String token, UserDto user) {}

    // ---------- vaccines ----------
    public record VaccineRequest(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 500) String description,
            @NotNull @Min(1) @Max(20) Integer totalDoses,
            @NotNull @Min(0) @Max(3650) Integer intervalDays) {}

    public record VaccineDto(Long id, String name, String description, int totalDoses, int intervalDays) {}

    // ---------- vaccinations ----------
    public record VaccinationCreateRequest(
            @NotNull Long patientId,
            @NotNull Long vaccineId,
            @NotNull @Min(1) Integer doseNumber,
            @NotNull LocalDate dateAdministered,
            @Size(max = 50) String batchNumber,
            @Size(max = 500) String notes) {}

    public record VaccinationUpdateRequest(
            @NotNull @Min(1) Integer doseNumber,
            @NotNull LocalDate dateAdministered,
            @Size(max = 50) String batchNumber,
            @Size(max = 500) String notes) {}

    public record VaccinationDto(Long id, Long patientId, String patientName, Long vaccineId, String vaccineName,
                                 int doseNumber, int totalDoses, LocalDate dateAdministered, LocalDate nextDueDate,
                                 boolean overdue, String administeredBy, String batchNumber, String notes) {}

    // ---------- reminders & stats ----------
    public record ReminderDto(Long id, String vaccineName, int doseNumber, LocalDate dueDate,
                              boolean overdue, boolean emailSent, Instant createdAt) {}

    public record StatsDto(long patients, long doctors, long admins, long vaccines, long dosesRecorded,
                           long overdue, long dueSoon, long remindersSent) {}
}
