package com.vaxtracker.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReminderScheduler {
    private static final Logger log = LoggerFactory.getLogger(ReminderScheduler.class);
    private final ReminderService reminderService;

    public ReminderScheduler(ReminderService reminderService) {
        this.reminderService = reminderService;
    }

    /** Daily run (cron and timezone are configurable). */
    @Scheduled(cron = "${app.reminders.cron}", zone = "${app.timezone}")
    public void runDaily() {
        run("scheduled");
    }

    /** Catch-up run on startup: hosts that sleep (e.g. free tiers) may miss the daily trigger. Duplicates are impossible. */
    @EventListener(ApplicationReadyEvent.class)
    public void runOnStartup() {
        run("startup");
    }

    private void run(String trigger) {
        try {
            log.info("Running reminder job ({})", trigger);
            reminderService.generateDueReminders();
        } catch (Exception e) {
            log.error("Reminder job failed ({})", trigger, e);
        }
    }
}
