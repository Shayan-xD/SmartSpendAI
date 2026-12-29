package com.shayan.smart_spend.mapper;

import com.shayan.smart_spend.api.response.CategoryResponse;
import com.shayan.smart_spend.entity.CategoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CategoryMapper {

    CategoryResponse toResponse(CategoryEntity entity);
}