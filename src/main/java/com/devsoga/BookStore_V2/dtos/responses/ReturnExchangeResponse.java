package com.devsoga.BookStore_V2.dtos.responses;

import java.time.LocalDateTime;

public class ReturnExchangeResponse {
    private Long id;
    private String returnExchangeCode;
    private String reason;
    private Boolean status;
    private String orderCode;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReturnExchangeCode() { return returnExchangeCode; }
    public void setReturnExchangeCode(String returnExchangeCode) { this.returnExchangeCode = returnExchangeCode; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }

    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }

    public LocalDateTime getUpdatedDate() { return updatedDate; }
    public void setUpdatedDate(LocalDateTime updatedDate) { this.updatedDate = updatedDate; }
}
