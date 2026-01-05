package com.devsoga.BookStore_V2.dtos.responses;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PasswordResetResponse {
    private String message;
    private String email;
    private boolean success;
    private String tempPassword; // Only for internal use, not sent in actual response
}