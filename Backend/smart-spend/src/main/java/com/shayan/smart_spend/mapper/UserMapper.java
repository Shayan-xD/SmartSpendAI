package com.shayan.smart_spend.mapper;

import com.shayan.smart_spend.api.request.RegisterRequest;
import com.shayan.smart_spend.api.response.UserResponse;
import com.shayan.smart_spend.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    UserEntity toEntity(RegisterRequest request);

    UserResponse toResponse(UserEntity entity);
}