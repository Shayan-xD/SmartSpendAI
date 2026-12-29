package com.shayan.smart_spend.mapper;

import com.shayan.smart_spend.api.request.IncomeCreateRequest;
import com.shayan.smart_spend.api.request.IncomeUpdateRequest;
import com.shayan.smart_spend.api.response.IncomeResponse;
import com.shayan.smart_spend.entity.IncomeEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface IncomeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    IncomeEntity toEntity(IncomeCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntity(
            IncomeUpdateRequest request,
            @MappingTarget IncomeEntity entity
    );

    IncomeResponse toResponse(IncomeEntity entity);
}