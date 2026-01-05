package com.devsoga.BookStore_V2.dtos.requests;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
@Getter
@Setter
public class CreateCommentRequest {
	private String productCode; 
	private String customerCode; 
	private String customerName; 
	private String content; 
	private String parentCommentCode; 
}
