package com.vaxtracker.controller;

import com.vaxtracker.dto.Dtos.UserDto;
import com.vaxtracker.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@PreAuthorize("hasAnyRole('DOCTOR','ADMIN')")
public class PatientController {
    private final UserService users;

    public PatientController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public List<UserDto> search(@RequestParam(required = false) String q) {
        return users.patients(q);
    }

    @GetMapping("/{id}")
    public UserDto get(@PathVariable Long id) {
        return users.getPatient(id);
    }
}
