package com.devsoga.BookStore_V2.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.devsoga.BookStore_V2.enties.AccountEntity;

@Repository
public interface AccountRepository extends JpaRepository<AccountEntity, Integer> {
    
    List<AccountEntity> findByUsername(String username);
    
    List<AccountEntity> findByPhoneNumber(String phoneNumber);

    // convenience lookup returning single account when email is unique
    java.util.Optional<AccountEntity> findByEmail(String email);

    // convenience single-result lookup by phone
    java.util.Optional<AccountEntity> findFirstByPhoneNumber(String phoneNumber);

    // find account by accountCode
    java.util.Optional<AccountEntity> findByAccountCode(String accountCode);
}
