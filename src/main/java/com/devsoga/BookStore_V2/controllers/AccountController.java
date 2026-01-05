package com.devsoga.BookStore_V2.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
// removed unused imports
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.devsoga.BookStore_V2.dtos.requests.PasswordResetRequest;
import com.devsoga.BookStore_V2.dtos.requests.RegisterRequest;
import com.devsoga.BookStore_V2.services.AccountService;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/v1/api/account")
public class AccountController {
    @Autowired
    private AccountService accountService;
    
    @GetMapping
    public BaseRespone getAllAccounts() {
        return accountService.getAllAccounts();
    }
    
    @GetMapping("/{username}")
    public BaseRespone helloAccount(@PathVariable String username) {
        return accountService.getAccountDetails(username);
    }

    @GetMapping("/phone/{phoneNumber}")
    public BaseRespone getByPhone(@PathVariable String phoneNumber) {
        return accountService.getAccountDetailsByPhone(phoneNumber);
    }

    // tạo cho user
    @PostMapping("/register")
    public BaseRespone registerAccount(@RequestBody RegisterRequest request) {
        return accountService.createAccount(request);
    }

    @PostMapping("/reset-password")
    public BaseRespone resetPassword(@Valid @RequestBody PasswordResetRequest request) {
        return accountService.resetCustomerPassword(request);
    }

    @PostMapping("/update/{username}")
    public BaseRespone updateAccount(@PathVariable String username, @Valid @RequestBody com.devsoga.BookStore_V2.dtos.requests.CustomerAccountUpdateRequest request) {
        return accountService.updateCustomerAccount(username, request);
    }

}
