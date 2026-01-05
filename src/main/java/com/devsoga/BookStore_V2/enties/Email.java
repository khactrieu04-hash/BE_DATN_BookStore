package com.devsoga.BookStore_V2.enties;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Email {
    @NotBlank(message = "Recipient email cannot be blank")
    private String toEmail;
    @NotBlank(message = "Subject email cannot be blank")
    private String subject;
    @NotBlank(message = "Body email cannot be blank")
    private String body;
}
