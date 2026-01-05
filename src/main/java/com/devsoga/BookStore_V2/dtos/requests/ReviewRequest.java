package com.devsoga.BookStore_V2.dtos.requests;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ReviewRequest {
    private String productCode;
    private String customerCode;
    private Integer rating;
    private String content;
}
