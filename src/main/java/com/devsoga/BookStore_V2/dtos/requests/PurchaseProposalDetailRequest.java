package com.devsoga.BookStore_V2.dtos.requests;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class PurchaseProposalDetailRequest {
    private String proposalDetailCode;
    private String productCode;
    private Integer proposedQuantity;
    private BigDecimal proposedPrice;
    private Integer currentStock;
    
}
