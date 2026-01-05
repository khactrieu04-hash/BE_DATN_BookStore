package com.devsoga.BookStore_V2.repositories;

import com.devsoga.BookStore_V2.enties.PurchaseProposalDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PurchaseProposalDetailRepository extends JpaRepository<PurchaseProposalDetailEntity, Integer> {
    Optional<PurchaseProposalDetailEntity> findByProposalDetailCode(String proposalDetailCode);
}
