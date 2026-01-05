package com.devsoga.BookStore_V2.controllers;

import com.devsoga.BookStore_V2.dtos.requests.BackupScheduleRequest;
import com.devsoga.BookStore_V2.dtos.responses.BackupScheduleResponse;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.BackupScheduleService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/api/admin/database/schedule")
@Slf4j
@CrossOrigin
public class BackupScheduleController {

    @Autowired
    private BackupScheduleService backupScheduleService;

    /**
     * Get current backup schedule configuration
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public BaseRespone getCurrentSchedule() {
        log.info("Getting current backup schedule");
        return backupScheduleService.getCurrentSchedule();
    }

    /**
     * Update backup schedule configuration
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public BaseRespone updateSchedule(@Valid @RequestBody BackupScheduleRequest request) {
        log.info("Updating backup schedule: dailyCron={}, cleanupCron={}, startupDelayMs={}", 
                 request.getDailyCron(), request.getCleanupCron(), request.getStartupDelayMs());
        
        return backupScheduleService.updateSchedule(request);
    }

    /**
     * Update only daily backup cron
     */
    @PostMapping("/daily")
    @PreAuthorize("hasRole('ADMIN')")
    public BaseRespone updateDailyCron(@RequestParam String cron) {
        log.info("Updating daily backup cron: {}", cron);
        
        BackupScheduleRequest request = new BackupScheduleRequest();
        request.setDailyCron(cron);
        
        return backupScheduleService.updateSchedule(request);
    }

    /**
     * Update only cleanup cron
     */
    @PostMapping("/cleanup")
    @PreAuthorize("hasRole('ADMIN')")
    public BaseRespone updateCleanupCron(@RequestParam String cron) {
        log.info("Updating cleanup cron: {}", cron);
        
        BackupScheduleRequest request = new BackupScheduleRequest();
        request.setCleanupCron(cron);
        
        return backupScheduleService.updateSchedule(request);
    }

    /**
     * Update only startup delay
     */
    @PostMapping("/startup-delay")
    @PreAuthorize("hasRole('ADMIN')")
    public BaseRespone updateStartupDelay(@RequestParam Long delayMs) {
        log.info("Updating startup backup delay: {} ms", delayMs);
        
        BackupScheduleRequest request = new BackupScheduleRequest();
        request.setStartupDelayMs(delayMs);
        
        return backupScheduleService.updateSchedule(request);
    }

    /**
     * Reset schedule to default values
     */
    @PostMapping("/reset")
    @PreAuthorize("hasRole('ADMIN')")
    public BaseRespone resetToDefaults() {
        log.info("Resetting backup schedule to defaults");
        
        BackupScheduleRequest request = new BackupScheduleRequest();
        request.setDailyCron("0 0 2 * * *");           // Daily at 02:00
        request.setCleanupCron("0 0 3 * * SUN");       // Sunday at 03:00
        request.setStartupDelayMs(60000L);              // 1 minute
        
        return backupScheduleService.updateSchedule(request);
    }
}