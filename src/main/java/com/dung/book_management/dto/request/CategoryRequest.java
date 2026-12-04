package com.dung.book_management.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(@NotBlank(message = "Ten the loai khong duoc de trong") String name) {

}
