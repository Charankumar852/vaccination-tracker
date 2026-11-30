package com.vaxtracker.controller;

import com.vaxtracker.dto.Dtos.*;
import com.vaxtracker.model.Role;
import com.vaxtracker.service.AdminService;
import com.vaxtracker.service.ReminderService;
import com.vaxtracker.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final UserService users;
    private final AdminService admin;
    private final ReminderService reminders;

    public AdminController(UserService users, AdminService admin, ReminderService reminders) {
        this.users = users;
        this.admin = admin;
        this.reminders = reminders;
    }

    @GetMapping("/stats")
    public StatsDto stats() {
        return admin.stats();
    }

    @GetMapping("/users")
    public List<UserDto> list(@RequestParam(required = false) Role role) {
        return users.list(role);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserDto create(@Valid @RequestBody CreateUserRequest r) {
        return users.adminCreate(r);
    }

    @PatchMapping("/users/{id}/enabled")
    public UserDto setEnabled(@PathVariable Long id, @Valid @RequestBody SetEnabledRequest r, Authentication auth) {
        return users.setEnabled(id, r.enabled(), auth.getName());
    }

    @PostMapping("/reminders/run")
    public Map<String, Integer> runReminders() {
        return Map.of("created", reminders.generateDueReminders());
    }
}
