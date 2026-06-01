package com.camerounaventure.module.user.mapper;

import com.camerounaventure.module.user.dto.response.UserDetailResponse;
import com.camerounaventure.module.user.dto.response.UserSummaryResponse;
import com.camerounaventure.module.user.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "role.name", target = "roleName")
    UserSummaryResponse toSummaryResponse(User user);

    @Mapping(source = "role.name", target = "roleName")
    UserDetailResponse toDetailResponse(User user);
}
