package com.capus.edu.mapper;

import com.capus.edu.DTO.JwtResponseDTO;
import com.capus.edu.Model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AuthMapper {

    @Mapping(source = "user.username", target = "username")
    @Mapping(source = "user.role", target = "role")
    @Mapping(source = "token", target = "token")
    JwtResponseDTO toAuthResponse(User user, String token);
}