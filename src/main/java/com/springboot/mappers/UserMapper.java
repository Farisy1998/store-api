package com.springboot.mappers;

import com.springboot.dtos.RegisterUserRequest;
import com.springboot.dtos.UpdateUserRequest;
import com.springboot.dtos.UserDto;
import com.springboot.entities.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    User toEntity(RegisterUserRequest userRequest);
    void update(UpdateUserRequest userRequest, @MappingTarget User user);
}
