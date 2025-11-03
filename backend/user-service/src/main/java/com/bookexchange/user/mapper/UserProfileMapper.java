package com.bookexchange.user.mapper;

import com.bookexchange.user.domain.UserProfile;
import com.bookexchange.user.dto.UpdateUserProfileRequest;
import com.bookexchange.user.dto.UserProfileResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserProfileMapper {

    @Mapping(
            target = "avatarUrl",
            expression = "java( (entity.getAvatarPath() == null || entity.getAvatarPath().isBlank()) " +
                    "? null " +
                    ": \"/media/\" + entity.getAvatarPath().replace(\"\\\\\\\\\", \"/\") )"
    )
    UserProfileResponse toResponse(UserProfile entity);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "email", ignore = true)
    void updateEntity(@MappingTarget UserProfile entity, UpdateUserProfileRequest dto);
}
