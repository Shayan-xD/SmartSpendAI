package com.shayan.smart_spend.repository;

import com.shayan.smart_spend.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoryRepository extends JpaRepository<CategoryEntity, Long> {

    boolean existsByName(String name);
    Optional<CategoryEntity> findByNameIgnoreCase(String name);
}