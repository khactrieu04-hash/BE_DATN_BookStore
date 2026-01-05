package com.devsoga.BookStore_V2.controllers;

import com.devsoga.BookStore_V2.dtos.requests.DatabaseBackupRequest;
import com.devsoga.BookStore_V2.dtos.requests.DatabaseRestoreRequest;
import com.devsoga.BookStore_V2.dtos.requests.DeleteBackupsRequest;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import com.devsoga.BookStore_V2.services.DatabaseBackupService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/api/admin/database")
@PreAuthorize("hasRole('ADMIN')")
public class DatabaseBackupController {

    @Autowired
    private DatabaseBackupService databaseBackupService;

    /**
     * Create a new database backup
     */
    @PostMapping("/backup")
    public BaseRespone createBackup(@Valid @RequestBody DatabaseBackupRequest request) {
        return databaseBackupService.createBackup(request);
    }

    /**
     * Restore database from backup file
     */
    @PostMapping("/restore")
    public BaseRespone restoreDatabase(@Valid @RequestBody DatabaseRestoreRequest request) {
        return databaseBackupService.restoreDatabase(request);
    }

    /**
     * List all available backup files
     */
    @GetMapping("/backups")
    public BaseRespone listBackups() {
        return databaseBackupService.listBackups();
    }

    /**
     * Delete multiple backup files
     */
    @PostMapping("/backups/delete")
    public BaseRespone deleteBackup(@RequestBody DeleteBackupsRequest request) {
        if (request == null || request.getFileName() == null || request.getFileName().isEmpty()) {
            BaseRespone resp = new BaseRespone();
            resp.setStatusCode(400);
            resp.setMessage("No file name provided");
            return resp;
        }

        return databaseBackupService.deleteBackup(request.getFileName());
    }

    /**
     * Delete a specific backup file
     */
    @DeleteMapping("/backup/{fileName}")
    public BaseRespone deleteBackup(@PathVariable String fileName) {
        return databaseBackupService.deleteBackup(fileName);
    }

    /**
     * Manually trigger cleanup of old backup files
     */
    @PostMapping("/cleanup")
    public BaseRespone cleanupOldBackups() {
        try {
            databaseBackupService.cleanupOldBackups();
            BaseRespone response = new BaseRespone();
            response.setStatusCode(200);
            response.setMessage("Backup cleanup completed successfully");
            return response;
        } catch (Exception e) {
            BaseRespone response = new BaseRespone();
            response.setStatusCode(500);
            response.setMessage("Backup cleanup failed: " + e.getMessage());
            return response;
        }
    }

    /**
     * Create a quick backup with default settings
     */
    @PostMapping("/backup/quick")
    public BaseRespone createQuickBackup() {
        DatabaseBackupRequest request = new DatabaseBackupRequest();
        request.setBackupName("quick_backup");
        request.setDescription("Quick backup created via API");
        request.setIncludeData(true);
        request.setIncludeSchema(true);
        
        return databaseBackupService.createBackup(request);
    }
}