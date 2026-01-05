package com.devsoga.BookStore_V2.dtos.responses;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class PurchaseProposalResponse {
    private Integer id;
    private String proposalCode;
    private String status;
    private String employeeCode;
    private String supplierCode;
    private String reason;
    private String notes;
    private BigDecimal totalAmount;
    private String description;
    private List<PurchaseProposalDetailResponse> details;
    private LocalDateTime createdDate;
}
