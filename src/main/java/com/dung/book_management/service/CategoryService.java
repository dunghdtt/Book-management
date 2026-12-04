package com.dung.book_management.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.dung.book_management.dto.request.CategoryRequest;
import com.dung.book_management.dto.response.BookResponse;
import com.dung.book_management.dto.response.CategoryResponse;
import com.dung.book_management.exception.CategoryHasBooksException;
import com.dung.book_management.exception.CategoryNotFoundException;

import com.dung.book_management.exception.DuplicateCategoryException;
import com.dung.book_management.mapper.BookMapper;
import com.dung.book_management.mapper.CategoryMapper;

import com.dung.book_management.model.Category;
import com.dung.book_management.repository.BookRepository;
import com.dung.book_management.repository.CategoryRepository;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;

    public CategoryService(CategoryRepository categoryRepository, BookRepository bookRepository) {
        this.categoryRepository = categoryRepository;
        this.bookRepository = bookRepository;

    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream().map(CategoryMapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        return CategoryMapper.toResponse(findCategory(id));
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateCategoryException(request.name());
        }
        Category saved = categoryRepository.save(CategoryMapper.toEntity(request));
        return CategoryMapper.toResponse(saved);
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = findCategory(id);
        if (!category.getName().equalsIgnoreCase(request.name())
                && categoryRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateCategoryException(request.name());
        }
        CategoryMapper.updateEntity(category, request);
        return CategoryMapper.toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        if (bookRepository.existsByCategoriesId(id)) {
            throw new CategoryHasBooksException(id);
        }
        categoryRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new CategoryNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findBookOfCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        return bookRepository.findByCategoriesId(id).stream().map(BookMapper::toResponse).toList();
    }
}
