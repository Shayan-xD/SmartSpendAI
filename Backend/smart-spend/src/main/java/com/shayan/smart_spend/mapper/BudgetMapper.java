package com.shayan.smart_spend.mapper;

import com.shayan.smart_spend.api.request.BudgetCreateRequest;
import com.shayan.smart_spend.api.request.BudgetUpdateRequest;
import com.shayan.smart_spend.api.response.BudgetResponse;
import com.shayan.smart_spend.entity.BudgetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface BudgetMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    BudgetEntity toEntity(BudgetCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntity(
            BudgetUpdateRequest request,
            @MappingTarget BudgetEntity entity
    );

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "amountSpent", ignore = true)
    @Mapping(target = "remainingAmount", ignore = true)
    BudgetResponse toResponse(BudgetEntity entity);
}