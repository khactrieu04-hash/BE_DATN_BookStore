package com.devsoga.BookStore_V2.enties;

import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "reward_points_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RewardPointsConfigEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "reward_points_config_code", unique = true, nullable = false)
    private String rewardPointsConfigCode;

    @Column(name = "points_per_order")
    private Integer pointsPerOrder = 0;

    @Column(name = "points_per_review")
    private Integer pointsPerReview = 0;

    @Column(name = "created_date")
    private LocalDateTime createdDate;

    @Column(name = "updated_date")
    private LocalDateTime updatedDate;
}
