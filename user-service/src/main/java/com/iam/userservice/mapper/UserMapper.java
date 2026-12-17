package com.iam.userservice.mapper;

import com.iam.userservice.dto.CreateUserProfileRequest;
import com.iam.userservice.dto.UserProfileResponse;
import com.iam.userservice.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(CreateUserProfileRequest request);

    UserProfileResponse toResponse(User user);
}
