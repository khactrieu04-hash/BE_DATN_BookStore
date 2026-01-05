package com.devsoga.BookStore_V2.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DatabaseBackupRequest {
    
    @NotBlank(message = "Backup name is required")
    private String backupName;
    
    private String description;
    
    private boolean includeData = true;
    
    private boolean includeSchema = true;
    
    // Optional: specific tables to backup (if empty, backup all tables)
    private String[] tables;
}