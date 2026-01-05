package com.devsoga.BookStore_V2.dtos.requests;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BackupScheduleRequest {

    @Pattern(regexp = "^\\s*([0-5]?[0-9])\\s+([0-5]?[0-9])\\s+([01]?[0-9]|2[0-3])\\s+([1-9]|[12][0-9]|3[01]|\\*)\\s+([1-9]|1[0-2]|\\*)\\s+(\\*|MON|TUE|WED|THU|FRI|SAT|SUN)\\s*$", 
             message = "Invalid cron expression format. Expected format: 'seconds minutes hours day month dayOfWeek'")
    private String dailyCron;

    @Pattern(regexp = "^\\s*([0-5]?[0-9])\\s+([0-5]?[0-9])\\s+([01]?[0-9]|2[0-3])\\s+([1-9]|[12][0-9]|3[01]|\\*)\\s+([1-9]|1[0-2]|\\*)\\s+(\\*|MON|TUE|WED|THU|FRI|SAT|SUN)\\s*$", 
             message = "Invalid cron expression format. Expected format: 'seconds minutes hours day month dayOfWeek'")
    private String cleanupCron;

    @Min(value = 1000, message = "Startup delay must be at least 1000 milliseconds (1 second)")
    private Long startupDelayMs;
}