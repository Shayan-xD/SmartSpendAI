package com.shayan.smart_spend.mapper;

import com.shayan.smart_spend.api.request.SavingGoalCreateRequest;
import com.shayan.smart_spend.api.request.SavingGoalUpdateRequest;
import com.shayan.smart_spend.api.response.SavingGoalResponse;
import com.shayan.smart_spend.entity.SavingGoalEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;

import java.math.BigDecimal;
import java.math.RoundingMode;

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

    @Mapping(target = "completionPercentage", source = "entity", qualifiedByName = "completionPercentage")
    SavingGoalResponse toResponse(SavingGoalEntity entity);

    /**
     * Calculates how much of the target has been saved, from 0 to 100.
     *
     * <p>Rounded down, so a goal only shows 100 once it is fully reached.</p>
     *
     * @param entity saving goal
     * @return percentage with two decimals, or 0 if there is no target or nothing saved
     */
    @Named("completionPercentage")
    default BigDecimal completionPercentage(SavingGoalEntity entity) {
        BigDecimal target = entity.getTargetAmount();
        BigDecimal current = entity.getCurrentAmount();

        if (target == null || current == null || target.signum() <= 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal hundred = BigDecimal.valueOf(100);
        return current
                .multiply(hundred)
                .divide(target, 2, RoundingMode.DOWN)
                .min(hundred);
    }
}