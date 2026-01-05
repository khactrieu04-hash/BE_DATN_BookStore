package com.devsoga.BookStore_V2.dtos.responses;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.Data;
@Data
public class CommentRespone {
	private String commentCode;
	private String productCode;
	private String customerCode;
	private String content;
	private Boolean status;
	private LocalDateTime createdDate;
	private String parentCommentCode;
	private List<CommentRespone> replies = new ArrayList<>();
}
