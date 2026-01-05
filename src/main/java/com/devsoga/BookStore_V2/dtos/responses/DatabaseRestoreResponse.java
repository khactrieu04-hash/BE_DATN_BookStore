package com.devsoga.BookStore_V2.dtos.responses;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DatabaseRestoreResponse {
    
    private String restoreId;
    
    private String backupFileName;
    
    private LocalDateTime restoredAt;
    
    private String status; // SUCCESS, FAILED, IN_PROGRESS
    
    private String errorMessage;
    
    private long executionTimeMs;
    
    private int tablesRestored;
    
    private int recordsRestored;
}