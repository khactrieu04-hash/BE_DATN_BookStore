package com.devsoga.BookStore_V2.dtos.requests;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerAccountUpdateRequest {

    @Size(min = 3, max = 50, message = "Username must be 3..50 characters")
    private String username;

    @Email(message = "Invalid email format")
    private String email;

    @Size(min = 6, message = "Password must be at least 6 characters")
    private String password;

    private String phoneNumber;

    // allow updating account status (true = enabled, false = disabled)
    private Boolean status;

    private String customerName;
    private String address;
}