package com.vaxtracker.service;

import com.vaxtracker.config.AppClock;
import com.vaxtracker.dto.Dtos.StatsDto;
import com.vaxtracker.model.Role;
import com.vaxtracker.repository.ReminderRepository;
import com.vaxtracker.repository.UserRepository;
import com.vaxtracker.repository.VaccinationRepository;
import com.vaxtracker.repository.VaccineRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class AdminService {
    private final UserRepository users;
    private final VaccineRepository vaccines;
    private final VaccinationRepository vaccinations;
    private final ReminderRepository reminders;
    private final AppClock clock;
    private final int daysBefore;

    public AdminService(UserRepository users, VaccineRepository vaccines, VaccinationRepository vaccinations,
                        ReminderRepository reminders, AppClock clock,
                        @Value("${app.reminders.days-before}") int daysBefore) {
        this.users = users;
        this.vaccines = vaccines;
        this.vaccinations = vaccinations;
        this.reminders = reminders;
        this.clock = clock;
        this.daysBefore = daysBefore;
    }

    @Transactional(readOnly = true)
    public StatsDto stats() {
        LocalDate today = clock.today();
        return new StatsDto(
                users.countByRole(Role.PATIENT), users.countByRole(Role.DOCTOR), users.countByRole(Role.ADMIN),
                vaccines.count(), vaccinations.count(),
                vaccinations.countByNextDueDateBefore(today),
                vaccinations.countByNextDueDateBetween(today, today.plusDays(daysBefore)),
                reminders.count());
    }
}
