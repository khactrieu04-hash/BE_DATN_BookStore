package com.devsoga.BookStore_V2.dtos.responses;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DatabaseBackupResponse {
    
    private String backupId;
    
    private String backupName;
    
    private String fileName;
    
    private String description;
    
    private LocalDateTime createdAt;
    
    private long fileSizeBytes;
    
    private String status; // SUCCESS, FAILED, IN_PROGRESS
    
    private String errorMessage;
    
    private boolean includeData;
    
    private boolean includeSchema;
    
    private String[] tables;
}