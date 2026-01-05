package com.devsoga.BookStore_V2.dtos.responses;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class PurchaseProposalDetailResponse {
    private Integer id;
    private String proposalDetailCode;
    private String productCode;
    private Integer proposedQuantity;
    private BigDecimal proposedPrice;
    private Integer currentStock;
    private LocalDateTime createdDate;
}
