package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.RewardPointsConfigRequest;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;

public interface RewardPointsConfigService {
    BaseRespone getByCode(String code);
    BaseRespone getAll();
    BaseRespone create(RewardPointsConfigRequest req);
    BaseRespone update(String code, RewardPointsConfigRequest req);
    BaseRespone delete(String code);
}
