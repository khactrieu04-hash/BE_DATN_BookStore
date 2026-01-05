package com.devsoga.BookStore_V2.dtos.responses;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class ShiftHistoryResponse {
    private Integer id;
    private String shiftHistoryCode;
    private String accountCode;
    private LocalDateTime openTime;
    private LocalDateTime closeTime;
    private Integer totalOrders;
    private BigDecimal totalAmount;
    private String notes;
    private String status;
}
