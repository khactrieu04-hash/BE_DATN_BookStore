package com.devsoga.BookStore_V2.dtos.requests;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DatabaseRestoreRequest {
    
    @NotBlank(message = "Backup file name is required")
    private String backupFileName;
    
    private boolean dropExistingTables = false;
    
    private boolean createDatabase = false;
}