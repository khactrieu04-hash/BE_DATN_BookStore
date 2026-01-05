package com.devsoga.BookStore_V2.dtos.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EmailRequest {
    @NotBlank(message = "Recipient email cannot be blank")
    @Email(message = "Invalid email format")
    private String toEmail;
    
    @NotBlank(message = "Subject cannot be blank")
    private String subject;
    
    @NotBlank(message = "Email body cannot be blank")
    private String body;
    
    private String attachmentPath;
}