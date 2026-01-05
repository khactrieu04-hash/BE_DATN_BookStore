package com.devsoga.BookStore_V2.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.devsoga.BookStore_V2.enties.Email;
import com.devsoga.BookStore_V2.services.EmailService;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/v1/api/emails")
@Slf4j
public class EmailController {
 
    @Autowired
    private EmailService emailService;


    @PostMapping()
    public ResponseEntity<Void> sendEmail(@Valid @RequestBody Email emailRequest) {
        emailService.sendEmail(emailRequest);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}
