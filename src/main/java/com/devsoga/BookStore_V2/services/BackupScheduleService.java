package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.BackupScheduleRequest;
import com.devsoga.BookStore_V2.dtos.responses.BackupScheduleResponse;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.support.CronExpression;

import lombok.extern.slf4j.Slf4j;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@Slf4j
public class BackupScheduleService {

    @Value("${backup.cron.daily:0 0 2 * * *}")
    private String currentDailyCron;

    @Value("${backup.cron.cleanup:0 0 3 * * SUN}")
    private String currentCleanupCron;

    @Value("${backup.startup.delay-ms:60000}")
    private Long currentStartupDelayMs;

    @Value("${backup.scheduled.enabled:true}")
    private boolean scheduledEnabled;

    private final ConfigurableEnvironment environment;
    private final ScheduledBackupService scheduledBackupService;

    private static final String PROPERTIES_FILE = "src/main/resources/application.properties";

    public BackupScheduleService(ConfigurableEnvironment environment, ScheduledBackupService scheduledBackupService) {
        this.environment = environment;
        this.scheduledBackupService = scheduledBackupService;
    }

    /**
     * Get current backup schedule configuration
     */
    public BaseRespone getCurrentSchedule() {
        try {
            BackupScheduleResponse response = BackupScheduleResponse.builder()
                    .dailyCron(currentDailyCron)
                    .cleanupCron(currentCleanupCron)
                    .startupDelayMs(currentStartupDelayMs)
                    .dailyCronDescription(describeCron(currentDailyCron))
                    .cleanupCronDescription(describeCron(currentCleanupCron))
                    .startupDelayDescription(describeDelay(currentStartupDelayMs))
                    .scheduledBackupsEnabled(scheduledEnabled)
                    .lastUpdated(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .message("Current backup schedule retrieved successfully")
                    .build();

            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(200);
            baseResponse.setMessage("Current backup schedule retrieved successfully");
            baseResponse.setData(response);
            return baseResponse;
        } catch (Exception e) {
            log.error("Failed to get current schedule", e);
            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(500);
            baseResponse.setMessage("Failed to retrieve backup schedule: " + e.getMessage());
            return baseResponse;
        }
    }

    /**
     * Update backup schedule configuration
     */
    public BaseRespone updateSchedule(BackupScheduleRequest request) {
        try {
            // Validate cron expressions
            if (request.getDailyCron() != null && !isValidCron(request.getDailyCron())) {
                BaseRespone baseResponse = new BaseRespone();
                baseResponse.setStatusCode(400);
                baseResponse.setMessage("Invalid daily cron expression: " + request.getDailyCron());
                return baseResponse;
            }
            
            if (request.getCleanupCron() != null && !isValidCron(request.getCleanupCron())) {
                BaseRespone baseResponse = new BaseRespone();
                baseResponse.setStatusCode(400);
                baseResponse.setMessage("Invalid cleanup cron expression: " + request.getCleanupCron());
                return baseResponse;
            }

            // Update properties file
            updatePropertiesFile(request);

            // Update runtime environment
            updateRuntimeProperties(request);

            // Refresh scheduled service (if needed)
            scheduledBackupService.refreshSchedules();

            // Build response
            BackupScheduleResponse response = BackupScheduleResponse.builder()
                    .dailyCron(request.getDailyCron() != null ? request.getDailyCron() : currentDailyCron)
                    .cleanupCron(request.getCleanupCron() != null ? request.getCleanupCron() : currentCleanupCron)
                    .startupDelayMs(request.getStartupDelayMs() != null ? request.getStartupDelayMs() : currentStartupDelayMs)
                    .dailyCronDescription(describeCron(request.getDailyCron() != null ? request.getDailyCron() : currentDailyCron))
                    .cleanupCronDescription(describeCron(request.getCleanupCron() != null ? request.getCleanupCron() : currentCleanupCron))
                    .startupDelayDescription(describeDelay(request.getStartupDelayMs() != null ? request.getStartupDelayMs() : currentStartupDelayMs))
                    .scheduledBackupsEnabled(scheduledEnabled)
                    .lastUpdated(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .message("Backup schedule updated successfully")
                    .build();

            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(200);
            baseResponse.setMessage("Backup schedule updated successfully");
            baseResponse.setData(response);
            return baseResponse;

        } catch (Exception e) {
            log.error("Failed to update backup schedule", e);
            BaseRespone baseResponse = new BaseRespone();
            baseResponse.setStatusCode(500);
            baseResponse.setMessage("Failed to update backup schedule: " + e.getMessage());
            return baseResponse;
        }
    }

    /**
     * Validate cron expression
     */
    private boolean isValidCron(String cronExpression) {
        try {
            CronExpression.parse(cronExpression);
            return true;
        } catch (Exception e) {
            log.warn("Invalid cron expression: {}", cronExpression, e);
            return false;
        }
    }

    /**
     * Update properties file with new values
     */
    private void updatePropertiesFile(BackupScheduleRequest request) throws IOException {
        Path propertiesPath = Paths.get(PROPERTIES_FILE);
        if (!Files.exists(propertiesPath)) {
            log.warn("Properties file not found: {}", PROPERTIES_FILE);
            return;
        }

        String content = Files.readString(propertiesPath);

        if (request.getDailyCron() != null) {
            content = updatePropertyInContent(content, "backup.cron.daily", request.getDailyCron());
        }

        if (request.getCleanupCron() != null) {
            content = updatePropertyInContent(content, "backup.cron.cleanup", request.getCleanupCron());
        }

        if (request.getStartupDelayMs() != null) {
            content = updatePropertyInContent(content, "backup.startup.delay-ms", request.getStartupDelayMs().toString());
        }

        Files.writeString(propertiesPath, content);
        log.info("Updated properties file: {}", PROPERTIES_FILE);
    }

    /**
     * Update property value in content string
     */
    private String updatePropertyInContent(String content, String property, String newValue) {
        String regex = "^(" + Pattern.quote(property) + "\\s*=\\s*).*$";
        Pattern pattern = Pattern.compile(regex, Pattern.MULTILINE);
        Matcher matcher = pattern.matcher(content);
        
        if (matcher.find()) {
            return matcher.replaceFirst("$1" + newValue);
        } else {
            // Property not found, add it
            return content + "\n" + property + "=" + newValue;
        }
    }

    /**
     * Update runtime environment properties
     */
    private void updateRuntimeProperties(BackupScheduleRequest request) {
        Map<String, Object> updates = new HashMap<>();
        
        if (request.getDailyCron() != null) {
            updates.put("backup.cron.daily", request.getDailyCron());
            this.currentDailyCron = request.getDailyCron();
        }
        
        if (request.getCleanupCron() != null) {
            updates.put("backup.cron.cleanup", request.getCleanupCron());
            this.currentCleanupCron = request.getCleanupCron();
        }
        
        if (request.getStartupDelayMs() != null) {
            updates.put("backup.startup.delay-ms", request.getStartupDelayMs().toString());
            this.currentStartupDelayMs = request.getStartupDelayMs();
        }

        if (!updates.isEmpty()) {
            MapPropertySource propertySource = new MapPropertySource("backupScheduleUpdates", updates);
            environment.getPropertySources().addFirst(propertySource);
            log.info("Updated runtime properties: {}", updates.keySet());
        }
    }

    /**
     * Describe cron expression in human readable format
     */
    private String describeCron(String cron) {
        if (cron == null) return "Not configured";
        
        try {
            String[] parts = cron.split("\\s+");
            if (parts.length != 6) return "Invalid format";
            
            String seconds = parts[0];
            String minutes = parts[1];
            String hours = parts[2];
            String day = parts[3];
            String month = parts[4];
            String dayOfWeek = parts[5];
            
            StringBuilder description = new StringBuilder();
            
            if ("*".equals(dayOfWeek) && "*".equals(day)) {
                description.append("Every day");
            } else if (!"*".equals(dayOfWeek)) {
                description.append("Every ").append(dayOfWeek);
            } else if (!"*".equals(day)) {
                description.append("Day ").append(day).append(" of month");
            }
            
            description.append(" at ").append(hours).append(":").append(minutes.length() == 1 ? "0" + minutes : minutes);
            
            if (!"0".equals(seconds)) {
                description.append(":").append(seconds.length() == 1 ? "0" + seconds : seconds);
            }
            
            return description.toString();
        } catch (Exception e) {
            return "Invalid cron: " + cron;
        }
    }

    /**
     * Describe delay in human readable format
     */
    private String describeDelay(Long delayMs) {
        if (delayMs == null) return "Not configured";
        
        long seconds = delayMs / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        
        if (hours > 0) {
            return hours + " hour(s) " + (minutes % 60) + " minute(s)";
        } else if (minutes > 0) {
            return minutes + " minute(s) " + (seconds % 60) + " second(s)";
        } else {
            return seconds + " second(s)";
        }
    }
}