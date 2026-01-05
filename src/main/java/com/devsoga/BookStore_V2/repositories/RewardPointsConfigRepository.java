package com.devsoga.BookStore_V2.repositories;

import com.devsoga.BookStore_V2.enties.RewardPointsConfigEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface RewardPointsConfigRepository extends JpaRepository<RewardPointsConfigEntity, Integer> {
    Optional<RewardPointsConfigEntity> findByRewardPointsConfigCode(String code);
}
