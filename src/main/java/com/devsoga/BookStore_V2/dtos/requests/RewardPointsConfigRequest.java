package com.devsoga.BookStore_V2.dtos.requests;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RewardPointsConfigRequest {
    private String rewardPointsConfigCode;
    private Integer pointsPerOrder;
    private Integer pointsPerReview;
}
