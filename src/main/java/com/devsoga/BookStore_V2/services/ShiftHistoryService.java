package com.devsoga.BookStore_V2.services;

import com.devsoga.BookStore_V2.dtos.requests.ShiftHistoryRequest;
import com.devsoga.BookStore_V2.dtos.responses.ShiftHistoryResponse;
import com.devsoga.BookStore_V2.payload.respone.BaseRespone;

public interface ShiftHistoryService {
    BaseRespone create(ShiftHistoryRequest req);
    BaseRespone getAll();
    BaseRespone getByCode(String shiftHistoryCode);
    BaseRespone update(String shiftHistoryCode, ShiftHistoryRequest req);
    BaseRespone delete(String shiftHistoryCode);
}
