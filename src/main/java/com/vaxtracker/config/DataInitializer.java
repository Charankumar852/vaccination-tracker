package com.vaxtracker.config;

import com.vaxtracker.model.Role;
import com.vaxtracker.model.Vaccine;
import com.vaxtracker.repository.UserRepository;
import com.vaxtracker.repository.VaccineRepository;
import com.vaxtracker.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/** Creates the first admin account and a starter vaccine catalogue on an empty database. */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository users;
    private final VaccineRepository vaccines;
    private final UserService userService;
    private final String adminEmail;
    private final String adminPassword;
    private final String adminName;

    public DataInitializer(UserRepository users, VaccineRepository vaccines, UserService userService,
                           @Value("${app.admin.email}") String adminEmail,
                           @Value("${app.admin.password}") String adminPassword,
                           @Value("${app.admin.name}") String adminName) {
        this.users = users;
        this.vaccines = vaccines;
        this.userService = userService;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.adminName = adminName;
    }

    @Override
    public void run(String... args) {
        if (users.countByRole(Role.ADMIN) == 0) {
            userService.createUser(adminName, adminEmail, adminPassword, null, null, Role.ADMIN);
            log.warn("Created initial admin account {}. Change ADMIN_PASSWORD in production.", adminEmail);
        }
        if (vaccines.count() == 0) {
            seed("Hepatitis B", "Protects against hepatitis B infection", 3, 30);
            seed("HPV", "Human papillomavirus vaccine", 3, 60);
            seed("MMR", "Measles, mumps and rubella", 2, 28);
            seed("COVID-19", "Primary series", 2, 28);
            seed("Influenza", "Seasonal flu vaccine, one dose each season", 1, 0);
            seed("Typhoid", "Typhoid conjugate vaccine", 1, 0);
        }
    }

    private void seed(String name, String description, int doses, int interval) {
        Vaccine v = new Vaccine();
        v.setName(name);
        v.setDescription(description);
        v.setTotalDoses(doses);
        v.setIntervalDays(interval);
        vaccines.save(v);
    }
}
