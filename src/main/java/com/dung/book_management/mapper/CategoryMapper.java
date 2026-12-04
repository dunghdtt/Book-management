package com.dung.book_management.mapper;

import com.dung.book_management.dto.request.CategoryRequest;
import com.dung.book_management.dto.response.CategoryResponse;
import com.dung.book_management.model.Category;

public final class CategoryMapper {
    private CategoryMapper() {

    }

    public static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }

    public static Category toEntity(CategoryRequest request) {
        return new Category(request.name());
    }

    public static void updateEntity(Category category, CategoryRequest request) {
        category.setName(request.name());
    }
}
