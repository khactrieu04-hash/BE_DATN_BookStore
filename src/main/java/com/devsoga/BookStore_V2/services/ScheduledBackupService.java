package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.DatabaseBackupRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.support.CronTrigger;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Slf4j
@ConditionalOnProperty(value = "backup.scheduled.enabled", havingValue = "true", matchIfMissing = false)
public class ScheduledBackupService {

    @Autowired
    private DatabaseBackupService databaseBackupService;

    @Autowired
    private TaskScheduler taskScheduler;

    @Value("${backup.cron.daily:0 0 2 * * *}")
    private String dailyCron;

    @Value("${backup.cron.cleanup:0 0 3 * * SUN}")
    private String cleanupCron;

    @Value("${backup.startup.delay-ms:60000}")
    private long startupDelayMs;

    private volatile boolean schedulesRefreshed = false;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    /**
     * Daily backup (cron configurable via `backup.cron.daily`)
     */
    @Scheduled(cron = "${backup.cron.daily:0 0 2 * * *}")
    public void performDailyBackup() {
        try {
            log.info("Starting scheduled daily backup...");
            
            String timestamp = LocalDateTime.now().format(formatter);
            
            DatabaseBackupRequest request = new DatabaseBackupRequest();
            request.setBackupName("daily_backup_" + timestamp);
            request.setDescription("Automated daily backup created by scheduler");
            request.setIncludeData(true);
            request.setIncludeSchema(true);
            
            databaseBackupService.createBackup(request);
            
            log.info("Daily backup completed successfully");
            
        } catch (Exception e) {
            log.error("Daily backup failed", e);
        }
    }

    /**
     * Weekly cleanup of old backups (every Sunday at 3 AM)
     */
    @Scheduled(cron = "${backup.cron.cleanup:0 0 3 * * SUN}")
    public void performWeeklyCleanup() {
        try {
            log.info("Starting scheduled backup cleanup...");
            
            databaseBackupService.cleanupOldBackups();
            
            log.info("Backup cleanup completed successfully");
            
        } catch (Exception e) {
            log.error("Backup cleanup failed", e);
        }
    }

    /**
     * Emergency backup when application starts (optional)
     */
    // Run one-time startup backup after configured delay (ms)
    @EventListener(ApplicationReadyEvent.class)
    public void scheduleStartupBackup(ApplicationReadyEvent evt) {
        Thread t = new Thread(() -> {
            try {
                log.info("Startup backup scheduled to run after {} ms", startupDelayMs);
                Thread.sleep(startupDelayMs);
                performStartupBackup();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.warn("Startup backup thread interrupted", e);
            } catch (Exception e) {
                log.error("Startup backup failed", e);
            }
        }, "startup-backup-thread");
        t.setDaemon(true);
        t.start();
    }

    // Extracted method invoked by the startup thread
    public void performStartupBackup() {
        try {
            log.info("Starting application startup backup...");

            String timestamp = LocalDateTime.now().format(formatter);

            DatabaseBackupRequest request = new DatabaseBackupRequest();
            request.setBackupName("startup_backup_" + timestamp);
            request.setDescription("Automated backup created on application startup");
            request.setIncludeData(true);
            request.setIncludeSchema(true);

            databaseBackupService.createBackup(request);

            log.info("Startup backup completed successfully");

        } catch (Exception e) {
            log.error("Startup backup failed", e);
        }
    }

    /**
     * Method to refresh schedules when configuration changes
     * Note: @Scheduled annotations cannot be dynamically modified at runtime,
     * but this method allows for future enhancements or manual triggering
     */
    public void refreshSchedules() {
        log.info("Schedule refresh requested - current settings: dailyCron={}, cleanupCron={}, startupDelayMs={}", 
                 dailyCron, cleanupCron, startupDelayMs);
        
        // Mark that schedules have been refreshed
        this.schedulesRefreshed = true;
        
        // For dynamic scheduling implementation, we could:
        // 1. Cancel existing scheduled tasks
        // 2. Re-schedule with new cron expressions using TaskScheduler
        // 3. This would require more complex implementation with ScheduledFuture management
        
        log.info("Schedule refresh completed. Note: Changes will take effect on next application restart for @Scheduled methods.");
    }

    /**
     * Get current schedule status
     */
    public String getScheduleStatus() {
        return String.format("Daily: %s, Cleanup: %s, Startup Delay: %d ms, Refreshed: %b", 
                           dailyCron, cleanupCron, startupDelayMs, schedulesRefreshed);
    }
}