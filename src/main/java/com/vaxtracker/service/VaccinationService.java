package com.vaxtracker.service;

import com.vaxtracker.config.AppClock;
import com.vaxtracker.dto.Dtos.VaccinationCreateRequest;
import com.vaxtracker.dto.Dtos.VaccinationDto;
import com.vaxtracker.dto.Dtos.VaccinationUpdateRequest;
import com.vaxtracker.exception.ApiException;
import com.vaxtracker.model.Role;
import com.vaxtracker.model.User;
import com.vaxtracker.model.Vaccination;
import com.vaxtracker.model.Vaccine;
import com.vaxtracker.repository.ReminderRepository;
import com.vaxtracker.repository.UserRepository;
import com.vaxtracker.repository.VaccinationRepository;
import com.vaxtracker.repository.VaccineRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class VaccinationService {
    private final VaccinationRepository vaccinations;
    private final VaccineRepository vaccines;
    private final UserRepository users;
    private final ReminderRepository reminders;
    private final AppClock clock;

    public VaccinationService(VaccinationRepository vaccinations, VaccineRepository vaccines, UserRepository users,
                              ReminderRepository reminders, AppClock clock) {
        this.vaccinations = vaccinations;
        this.vaccines = vaccines;
        this.users = users;
        this.reminders = reminders;
        this.clock = clock;
    }

    private VaccinationDto toDto(Vaccination v) {
        LocalDate due = v.getNextDueDate();
        return new VaccinationDto(
                v.getId(), v.getPatient().getId(), v.getPatient().getName(),
                v.getVaccine().getId(), v.getVaccine().getName(),
                v.getDoseNumber(), v.getVaccine().getTotalDoses(),
                v.getDateAdministered(), due, due != null && due.isBefore(clock.today()),
                v.getAdministeredBy() == null ? null : v.getAdministeredBy().getName(),
                v.getBatchNumber(), v.getNotes());
    }

    @Transactional(readOnly = true)
    public List<VaccinationDto> forPatient(Long patientId) {
        return vaccinations.findByPatientWithDetails(patientId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<VaccinationDto> upcoming(int days) {
        LocalDate cutoff = clock.today().plusDays(days);
        return vaccinations.findDueOnOrBefore(cutoff).stream().map(this::toDto).toList();
    }

    @Transactional
    public VaccinationDto create(VaccinationCreateRequest r, String actorEmail) {
        User patient = users.findById(r.patientId()).orElseThrow(() -> ApiException.notFound("Patient not found"));
        if (patient.getRole() != Role.PATIENT) {
            throw ApiException.badRequest("Vaccinations can only be recorded for patients");
        }
        if (!patient.isEnabled()) {
            throw ApiException.badRequest("This patient account is disabled");
        }
        Vaccine vaccine = vaccines.findById(r.vaccineId()).orElseThrow(() -> ApiException.notFound("Vaccine not found"));
        User actor = users.findByEmail(actorEmail).orElseThrow(() -> ApiException.unauthorized("Please sign in again"));

        List<Vaccination> existing = vaccinations.findByPatientIdAndVaccineIdOrderByDoseNumberAsc(patient.getId(), vaccine.getId());
        validate(vaccine, r.doseNumber(), r.dateAdministered(), existing, null);

        Vaccination v = new Vaccination();
        v.setPatient(patient);
        v.setVaccine(vaccine);
        v.setAdministeredBy(actor);
        v.setDoseNumber(r.doseNumber());
        v.setDateAdministered(r.dateAdministered());
        v.setBatchNumber(blankToNull(r.batchNumber()));
        v.setNotes(blankToNull(r.notes()));
        vaccinations.saveAndFlush(v);
        recomputeSchedule(patient.getId(), vaccine);
        return toDto(v);
    }

    @Transactional
    public VaccinationDto update(Long id, VaccinationUpdateRequest r) {
        Vaccination v = vaccinations.findByIdWithDetails(id).orElseThrow(() -> ApiException.notFound("Record not found"));
        List<Vaccination> existing = vaccinations.findByPatientIdAndVaccineIdOrderByDoseNumberAsc(
                v.getPatient().getId(), v.getVaccine().getId());
        validate(v.getVaccine(), r.doseNumber(), r.dateAdministered(), existing, v.getId());

        v.setDoseNumber(r.doseNumber());
        v.setDateAdministered(r.dateAdministered());
        v.setBatchNumber(blankToNull(r.batchNumber()));
        v.setNotes(blankToNull(r.notes()));
        vaccinations.saveAndFlush(v);
        recomputeSchedule(v.getPatient().getId(), v.getVaccine());
        return toDto(v);
    }

    @Transactional
    public void delete(Long id) {
        Vaccination v = vaccinations.findByIdWithDetails(id).orElseThrow(() -> ApiException.notFound("Record not found"));
        Long patientId = v.getPatient().getId();
        Vaccine vaccine = v.getVaccine();
        vaccinations.delete(v);
        vaccinations.flush();
        recomputeSchedule(patientId, vaccine);
    }

    /**
     * Single source of truth for the schedule: only the latest recorded dose carries a nextDueDate,
     * and only while the series is incomplete. Stale reminders are removed so they can be regenerated correctly.
     */
    @Transactional
    public void recomputeSchedule(Long patientId, Vaccine vaccine) {
        List<Vaccination> doses = vaccinations.findByPatientIdAndVaccineIdOrderByDoseNumberAsc(patientId, vaccine.getId());
        if (doses.isEmpty()) {
            reminders.deleteAllFor(patientId, vaccine.getId());
            return;
        }
        for (Vaccination d : doses) {
            d.setNextDueDate(null);
        }
        Vaccination last = doses.get(doses.size() - 1);
        LocalDate due = null;
        if (last.getDoseNumber() < vaccine.getTotalDoses() && vaccine.getIntervalDays() > 0) {
            due = last.getDateAdministered().plusDays(vaccine.getIntervalDays());
        }
        last.setNextDueDate(due);
        vaccinations.saveAll(doses);
        vaccinations.flush();

        if (due == null) {
            reminders.deleteAllFor(patientId, vaccine.getId());
        } else {
            reminders.deleteStale(patientId, vaccine.getId(), last.getDoseNumber(), due);
        }
    }

    private void validate(Vaccine vaccine, int doseNumber, LocalDate date, List<Vaccination> existing, Long excludeId) {
        if (doseNumber < 1 || doseNumber > vaccine.getTotalDoses()) {
            throw ApiException.badRequest(vaccine.getName() + " has " + vaccine.getTotalDoses()
                    + " dose(s); dose number must be between 1 and " + vaccine.getTotalDoses());
        }
        if (date.isAfter(clock.today())) {
            throw ApiException.badRequest("Date administered cannot be in the future");
        }
        for (Vaccination d : existing) {
            if (excludeId != null && d.getId().equals(excludeId)) continue;
            if (d.getDoseNumber() == doseNumber) {
                throw ApiException.conflict("Dose " + doseNumber + " of " + vaccine.getName() + " is already recorded for this patient");
            }
            if (d.getDoseNumber() < doseNumber && d.getDateAdministered().isAfter(date)) {
                throw ApiException.badRequest("Dose " + d.getDoseNumber() + " was recorded on a later date than this dose");
            }
            if (d.getDoseNumber() > doseNumber && d.getDateAdministered().isBefore(date)) {
                throw ApiException.badRequest("Dose " + d.getDoseNumber() + " was recorded on an earlier date than this dose");
            }
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
