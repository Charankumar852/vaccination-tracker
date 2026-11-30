package com.vaxtracker.service;

import com.vaxtracker.model.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

/** Sends reminder emails when SMTP is configured; otherwise does nothing (reminders still appear in the app). */
@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final ObjectProvider<JavaMailSender> sender;
    private final boolean enabled;
    private final String from;

    public EmailService(ObjectProvider<JavaMailSender> sender,
                        @Value("${app.mail.enabled}") boolean enabled,
                        @Value("${app.mail.from}") String from) {
        this.sender = sender;
        this.enabled = enabled;
        this.from = from;
    }

    /** @return true if an email was handed to the SMTP server. Never throws. */
    public boolean sendReminder(User patient, String vaccineName, int doseNumber, LocalDate dueDate) {
        JavaMailSender mailSender = sender.getIfAvailable();
        if (!enabled || mailSender == null) return false;
        try {
            SimpleMailMessage m = new SimpleMailMessage();
            m.setFrom(from);
            m.setTo(patient.getEmail());
            m.setSubject("Vaccination reminder: " + vaccineName + " dose " + doseNumber);
            m.setText("Hello " + patient.getName() + ",\n\n"
                    + "Dose " + doseNumber + " of " + vaccineName + " is due on " + dueDate + ".\n"
                    + "Please book an appointment with your doctor or clinic.\n\n"
                    + "Vaccination Tracker");
            mailSender.send(m);
            return true;
        } catch (Exception e) {
            log.warn("Could not send reminder email to {}: {}", patient.getEmail(), e.getMessage());
            return false;
        }
    }
}
