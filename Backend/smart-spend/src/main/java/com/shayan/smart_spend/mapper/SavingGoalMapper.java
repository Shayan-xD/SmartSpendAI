package com.shayan.smart_spend.mapper;

import com.shayan.smart_spend.api.request.SavingGoalCreateRequest;
import com.shayan.smart_spend.api.request.SavingGoalUpdateRequest;
import com.shayan.smart_spend.api.response.SavingGoalResponse;
import com.shayan.smart_spend.entity.SavingGoalEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SavingGoalMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    SavingGoalEntity toEntity(SavingGoalCreateRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateEntity(
            SavingGoalUpdateRequest request,
            @MappingTarget SavingGoalEntity entity
    );

    @Mapping(target = "completionPercentage", ignore = true)
    SavingGoalResponse toResponse(SavingGoalEntity entity);
}