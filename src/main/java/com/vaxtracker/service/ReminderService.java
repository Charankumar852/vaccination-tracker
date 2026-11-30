package com.vaxtracker.service;

import com.vaxtracker.config.AppClock;
import com.vaxtracker.dto.Dtos.ReminderDto;
import com.vaxtracker.model.Reminder;
import com.vaxtracker.model.Vaccination;
import com.vaxtracker.repository.ReminderRepository;
import com.vaxtracker.repository.VaccinationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ReminderService {
    private static final Logger log = LoggerFactory.getLogger(ReminderService.class);

    private final VaccinationRepository vaccinations;
    private final ReminderRepository reminders;
    private final EmailService email;
    private final AppClock clock;
    private final int daysBefore;

    public ReminderService(VaccinationRepository vaccinations, ReminderRepository reminders, EmailService email,
                           AppClock clock, @Value("${app.reminders.days-before}") int daysBefore) {
        this.vaccinations = vaccinations;
        this.reminders = reminders;
        this.email = email;
        this.clock = clock;
        this.daysBefore = daysBefore;
    }

    /**
     * Creates a reminder for every dose due within the reminder window (or overdue) that has none yet.
     * Deliberately NOT one big transaction: each reminder is saved on its own, so a duplicate-key race
     * with another instance only skips that one reminder. The row is saved before the email is sent,
     * so a duplicate can never cause a second email.
     *
     * @return number of new reminders created
     */
    public int generateDueReminders() {
        LocalDate cutoff = clock.today().plusDays(daysBefore);
        int created = 0;
        for (Vaccination v : vaccinations.findDueOnOrBefore(cutoff)) {
            int nextDose = v.getDoseNumber() + 1;
            LocalDate due = v.getNextDueDate();
            Long patientId = v.getPatient().getId();
            Long vaccineId = v.getVaccine().getId();

            if (reminders.existsByPatientIdAndVaccineIdAndDoseNumberAndDueDate(patientId, vaccineId, nextDose, due)) {
                continue;
            }
            Reminder r = new Reminder();
            r.setPatient(v.getPatient());
            r.setVaccine(v.getVaccine());
            r.setDoseNumber(nextDose);
            r.setDueDate(due);
            try {
                r = reminders.saveAndFlush(r);
            } catch (DataIntegrityViolationException dup) {
                continue; // another instance created it first
            }
            created++;
            if (email.sendReminder(v.getPatient(), v.getVaccine().getName(), nextDose, due)) {
                r.setEmailSent(true);
                reminders.save(r);
            }
        }
        log.info("Reminder job finished: {} new reminder(s)", created);
        return created;
    }

    @Transactional(readOnly = true)
    public List<ReminderDto> forPatient(Long patientId) {
        LocalDate today = clock.today();
        return reminders.findForPatient(patientId).stream()
                .map(r -> new ReminderDto(r.getId(), r.getVaccine().getName(), r.getDoseNumber(), r.getDueDate(),
                        r.getDueDate().isBefore(today), r.isEmailSent(), r.getCreatedAt()))
                .toList();
    }
}
