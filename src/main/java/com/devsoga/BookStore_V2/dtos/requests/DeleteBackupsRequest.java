package com.devsoga.BookStore_V2.dtos.requests;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DeleteBackupsRequest {
    // Single file name to delete per request
    private String fileName;
}
