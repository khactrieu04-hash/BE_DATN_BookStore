package com.devsoga.BookStore_V2.dtos.requests;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class PurchaseProposalRequest {
    private String proposalCode;
    private String status; // PENDING, APPROVED, REJECTED
    private String employeeCode;
    private String supplierCode;
    private String reason;
    private String notes;
    private BigDecimal totalAmount;
    private String description;
    private java.util.List<PurchaseProposalDetailRequest> details;
}
