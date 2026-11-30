package com.vaxtracker.service;

import com.vaxtracker.dto.Dtos.CreateUserRequest;
import com.vaxtracker.dto.Dtos.UserDto;
import com.vaxtracker.exception.ApiException;
import com.vaxtracker.model.Role;
import com.vaxtracker.model.User;
import com.vaxtracker.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UserService {
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public UserService(UserRepository users, PasswordEncoder encoder) {
        this.users = users;
        this.encoder = encoder;
    }

    public static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getName(), u.getEmail(), u.getPhone(), u.getDateOfBirth(),
                u.getRole(), u.isEnabled(), u.getCreatedAt());
    }

    /** Creates and saves a user with an already validated role. */
    @Transactional
    public User createUser(String name, String email, String rawPassword, String phone,
                           java.time.LocalDate dob, Role role) {
        String normalized = normalizeEmail(email);
        if (users.existsByEmail(normalized)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        User u = new User();
        u.setName(name.trim());
        u.setEmail(normalized);
        u.setPassword(encoder.encode(rawPassword));
        u.setPhone(phone == null || phone.isBlank() ? null : phone.trim());
        u.setDateOfBirth(dob);
        u.setRole(role);
        u.setEnabled(true);
        return users.save(u);
    }

    @Transactional
    public UserDto adminCreate(CreateUserRequest r) {
        return toDto(createUser(r.name(), r.email(), r.password(), r.phone(), r.dateOfBirth(), r.role()));
    }

    @Transactional(readOnly = true)
    public User getByEmail(String email) {
        return users.findByEmail(email).orElseThrow(() -> ApiException.unauthorized("Please sign in again"));
    }

    @Transactional(readOnly = true)
    public List<UserDto> list(Role role) {
        List<User> list = role == null ? users.findAllByOrderByNameAsc() : users.findByRoleOrderByNameAsc(role);
        return list.stream().map(UserService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<UserDto> patients(String q) {
        List<User> list = (q == null || q.isBlank())
                ? users.findByRoleOrderByNameAsc(Role.PATIENT)
                : users.search(Role.PATIENT, q.trim());
        return list.stream().map(UserService::toDto).toList();
    }

    @Transactional(readOnly = true)
    public UserDto getPatient(Long id) {
        User u = users.findById(id).filter(x -> x.getRole() == Role.PATIENT)
                .orElseThrow(() -> ApiException.notFound("Patient not found"));
        return toDto(u);
    }

    @Transactional
    public UserDto setEnabled(Long id, boolean enabled, String actorEmail) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
        if (!enabled && u.getEmail().equalsIgnoreCase(actorEmail)) {
            throw ApiException.badRequest("You cannot disable your own account");
        }
        u.setEnabled(enabled);
        return toDto(u);
    }
}
