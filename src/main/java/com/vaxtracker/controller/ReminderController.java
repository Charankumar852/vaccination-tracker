package com.vaxtracker.controller;

import com.vaxtracker.dto.Dtos.ReminderDto;
import com.vaxtracker.service.ReminderService;
import com.vaxtracker.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/reminders")
public class ReminderController {
    private final ReminderService reminders;
    private final UserService users;

    public ReminderController(ReminderService reminders, UserService users) {
        this.reminders = reminders;
        this.users = users;
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<ReminderDto> mine(Authentication auth) {
        return reminders.forPatient(users.getByEmail(auth.getName()).getId());
    }
}
