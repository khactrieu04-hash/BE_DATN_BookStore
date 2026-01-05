package com.devsoga.BookStore_V2.dtos.requests;

public class ReturnExchangeRequest {
    private String returnExchangeCode;
    private String reason;
    private Boolean status;
    private String orderCode;

    public String getReturnExchangeCode() { return returnExchangeCode; }
    public void setReturnExchangeCode(String returnExchangeCode) { this.returnExchangeCode = returnExchangeCode; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public Boolean getStatus() { return status; }
    public void setStatus(Boolean status) { this.status = status; }

    public String getOrderCode() { return orderCode; }
    public void setOrderCode(String orderCode) { this.orderCode = orderCode; }
}
