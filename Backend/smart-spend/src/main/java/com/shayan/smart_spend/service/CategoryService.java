package com.shayan.smart_spend.service;

import com.shayan.smart_spend.api.response.CategoryResponse;

import java.util.List;

/**
 * Provides business operations related to expense categories.
 *
 * <p>Categories are used to classify expenses and budgets.
 * The initial categories are predefined and seeded through Flyway.</p>
 */
public interface CategoryService {

    /**
     * Retrieves a category by its unique identifier.
     *
     * @param id unique identifier of the category
     * @return category information
     * @throws RuntimeException if the category does not exist
     */
    CategoryResponse getCategoryById(Long id);

    /**
     * Retrieves all available categories.
     *
     * @return list of all categories
     */
    List<CategoryResponse> getAllCategories();
}