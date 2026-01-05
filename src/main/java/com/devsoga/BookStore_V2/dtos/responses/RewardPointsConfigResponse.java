package com.devsoga.BookStore_V2.dtos.responses;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RewardPointsConfigResponse {
    private Integer id;
    private String rewardPointsConfigCode;
    private Integer pointsPerOrder;
    private Integer pointsPerReview;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
}
