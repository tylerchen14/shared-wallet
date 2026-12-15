package com.tyler.shared_wallet.user;

import com.tyler.shared_wallet.user.dto.UserRequest;
import com.tyler.shared_wallet.user.dto.UserResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {

  UserResponse toResponse(User user);

  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  @Mapping(target = "passwordHash", ignore = true)
  void update(@MappingTarget User user, UserRequest.UPDATE data);
}
