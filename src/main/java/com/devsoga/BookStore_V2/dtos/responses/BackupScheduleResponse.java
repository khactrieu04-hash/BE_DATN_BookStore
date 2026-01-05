package com.devsoga.BookStore_V2.dtos.responses;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BackupScheduleResponse {
    
    private String dailyCron;
    private String cleanupCron;
    private Long startupDelayMs;
    private String dailyCronDescription;
    private String cleanupCronDescription;
    private String startupDelayDescription;
    private boolean scheduledBackupsEnabled;
    private String lastUpdated;
    private String message;
}