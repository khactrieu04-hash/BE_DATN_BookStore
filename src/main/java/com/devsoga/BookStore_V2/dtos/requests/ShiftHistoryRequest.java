package com.devsoga.BookStore_V2.dtos.requests;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class ShiftHistoryRequest {
    private String shiftHistoryCode;
    private String accountCode;

    @JsonProperty("openTime")
    private LocalDateTime openTime;

    @JsonProperty("closeTime")
    private LocalDateTime closeTime;

    private Integer totalOrders;
    private BigDecimal totalAmount;
    private String notes;
    private String status;
}
