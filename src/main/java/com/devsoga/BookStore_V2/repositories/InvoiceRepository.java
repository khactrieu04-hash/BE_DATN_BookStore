package com.devsoga.BookStore_V2.repositories;

import com.devsoga.BookStore_V2.enties.InvoiceEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface InvoiceRepository extends JpaRepository<InvoiceEntity, Integer> {
    Optional<InvoiceEntity> findByOrderCode(String orderCode);
    List<InvoiceEntity> findByCustomerEntity_CustomerCode(String customerCode);
    List<InvoiceEntity> findByCreatedDateBetween(LocalDateTime start, LocalDateTime end);
}
