package com.dung.book_management.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

public record BookPatchRequest(String title,
                @Min(value = 1450, message = "Nam san xuat phai tu 1450 tro len") Integer publishedYear,
                @Size(max = 20) String isbn) {

}
