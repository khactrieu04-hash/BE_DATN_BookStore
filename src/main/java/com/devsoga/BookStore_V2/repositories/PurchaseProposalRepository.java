package com.devsoga.BookStore_V2.repositories;

import com.devsoga.BookStore_V2.enties.PurchaseProposalEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PurchaseProposalRepository extends JpaRepository<PurchaseProposalEntity, Integer> {
    Optional<PurchaseProposalEntity> findByProposalCode(String proposalCode);
}
