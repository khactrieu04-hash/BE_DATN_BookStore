package com.devsoga.BookStore_V2.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.devsoga.BookStore_V2.enties.CustomerEntity;

public interface CustomerRepository extends JpaRepository<CustomerEntity, Integer> {

   
    Optional<CustomerEntity> findByCustomerCode(String customerCode);

    List<CustomerEntity> findByCustomerNameContainingIgnoreCase(String customerName);
    
    List<CustomerEntity> findByAccountEntity_AccountCode(String accountCode);
    
    // Find customers by account phone number or email
    List<CustomerEntity> findByAccountEntity_PhoneNumber(String phoneNumber);
    List<CustomerEntity> findByAccountEntity_Email(String email);
}
