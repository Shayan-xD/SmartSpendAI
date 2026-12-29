package com.shayan.smart_spend.controller;

import com.shayan.smart_spend.api.response.CategoryResponse;
import com.shayan.smart_spend.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for category-related operations.
 *
 * <p>Provides endpoints for retrieving expense categories.</p>
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * Retrieves a category by its ID.
     *
     * @param categoryId unique identifier of the category
     * @return requested category
     */
    @GetMapping("/{categoryId}")
    public ResponseEntity<CategoryResponse> getCategoryById(
            @PathVariable Long categoryId
    ) {
        return ResponseEntity.ok(
                categoryService.getCategoryById(categoryId)
        );
    }

    /**
     * Retrieves all available categories.
     *
     * @return list of all categories
     */
    @GetMapping
    public ResponseEntity<List<CategoryResponse>> getAllCategories() {
        return ResponseEntity.ok(
                categoryService.getAllCategories()
        );
    }
}