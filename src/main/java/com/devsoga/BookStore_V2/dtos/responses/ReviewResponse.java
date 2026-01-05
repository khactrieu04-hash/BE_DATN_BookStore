package com.devsoga.BookStore_V2.dtos.responses;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewResponse {
	private String reviewCode;
	private String productCode;
	private String customerCode;
	private String customerName;
	private Integer rating;
	private String content;
	private Boolean isVerifiedPurchase;
	private String status;
	private String categoryCode;
	private String categoryName;
	private LocalDateTime createdDate;
    private LocalDateTime updatedDate;

}
