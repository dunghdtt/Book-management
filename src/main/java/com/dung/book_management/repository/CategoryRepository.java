package com.dung.book_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dung.book_management.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByNameIgnoreCase(String name);

}
