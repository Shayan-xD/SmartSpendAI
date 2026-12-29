package com.shayan.smart_spend.service.serviceimpl;

import com.shayan.smart_spend.api.response.CategoryResponse;
import com.shayan.smart_spend.entity.CategoryEntity;
import com.shayan.smart_spend.exception.ResourceNotFoundException;
import com.shayan.smart_spend.mapper.CategoryMapper;
import com.shayan.smart_spend.repository.CategoryRepository;
import com.shayan.smart_spend.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of {@link CategoryService}.
 *
 * <p>Handles business operations related to expense categories
 * and communicates with the category repository.</p>
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    /**
     * {@inheritDoc}
     */
    @Override
    public CategoryResponse getCategoryById(Long id) {

        CategoryEntity category = categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Category not found with id: " + id
                        )
                );

        return categoryMapper.toResponse(category);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<CategoryResponse> getAllCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(categoryMapper::toResponse)
                .toList();
    }
}