package com.devsoga.BookStore_V2.repositories;

import com.devsoga.BookStore_V2.enties.ShiftHistoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShiftHistoryRepository extends JpaRepository<ShiftHistoryEntity, Integer> {
    List<ShiftHistoryEntity> findByAccountCode(String accountCode);
    java.util.Optional<ShiftHistoryEntity> findByShiftHistoryCode(String shiftHistoryCode);
    boolean existsByShiftHistoryCode(String shiftHistoryCode);
    void deleteByShiftHistoryCode(String shiftHistoryCode);
}
