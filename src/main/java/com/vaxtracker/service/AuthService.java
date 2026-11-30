package com.vaxtracker.service;

import com.vaxtracker.dto.Dtos.*;
import com.vaxtracker.exception.ApiException;
import com.vaxtracker.model.Role;
import com.vaxtracker.model.User;
import com.vaxtracker.repository.UserRepository;
import com.vaxtracker.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final UserService userService;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, UserService userService, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.userService = userService;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    /** Public sign-up always creates a PATIENT. Doctors and admins are created by an admin. */
    @Transactional
    public AuthResponse register(RegisterRequest r) {
        User u = userService.createUser(r.name(), r.email(), r.password(), r.phone(), r.dateOfBirth(), Role.PATIENT);
        return new AuthResponse(jwt.generate(u), UserService.toDto(u));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        User u = users.findByEmail(UserService.normalizeEmail(r.email()))
                .filter(x -> encoder.matches(r.password(), x.getPassword()))
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));
        if (!u.isEnabled()) {
            throw ApiException.forbidden("This account has been disabled. Contact an administrator.");
        }
        return new AuthResponse(jwt.generate(u), UserService.toDto(u));
    }
}
