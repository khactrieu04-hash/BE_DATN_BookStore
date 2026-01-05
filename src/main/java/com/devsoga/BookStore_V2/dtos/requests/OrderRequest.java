package com.devsoga.BookStore_V2.dtos.requests;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class OrderRequest {
	private String customerCode;
	private String employeeCode;
	private String promotionCustomerCode;
	private BigDecimal promotionCustomerValue;
	private String couponCode;
	private BigDecimal couponDiscountValue;
	private String orderType;
	private String paymentMethod;

	private String orderStatus;
	private String paymentStatus;
	private Boolean isPaid;

	private BigDecimal discount;
	private String note;
	private String address;
	private String phoneNumber;
	private List<OrderDetailRequest> details;
}
