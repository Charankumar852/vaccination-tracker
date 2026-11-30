package com.vaxtracker.controller;

import com.vaxtracker.dto.Dtos.*;
import com.vaxtracker.service.UserService;
import com.vaxtracker.service.VaccinationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vaccinations")
public class VaccinationController {
    private final VaccinationService service;
    private final UserService users;

    public VaccinationController(VaccinationService service, UserService users) {
        this.service = service;
        this.users = users;
    }

    /** A patient's own dose history. */
    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public List<VaccinationDto> mine(Authentication auth) {
        return service.forPatient(users.getByEmail(auth.getName()).getId());
    }

    @GetMapping("/patient/{patientId}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public List<VaccinationDto> forPatient(@PathVariable Long patientId) {
        return service.forPatient(patientId);
    }

    /** Doses due within the next N days (overdue included). */
    @GetMapping("/upcoming")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public List<VaccinationDto> upcoming(@RequestParam(defaultValue = "30") int days) {
        return service.upcoming(Math.max(0, Math.min(days, 365)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public VaccinationDto create(@Valid @RequestBody VaccinationCreateRequest r, Authentication auth) {
        return service.create(r, auth.getName());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    public VaccinationDto update(@PathVariable Long id, @Valid @RequestBody VaccinationUpdateRequest r) {
        return service.update(id, r);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
