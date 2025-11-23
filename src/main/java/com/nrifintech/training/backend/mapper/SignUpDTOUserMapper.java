package com.nrifintech.training.backend.mapper;

import com.nrifintech.training.backend.dto.SignUpRequestDTO;
import com.nrifintech.training.backend.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SignUpDTOUserMapper {
    @Mapping(target = "name.firstName", source = "firstName")
    @Mapping(target = "name.lastName", source = "lastName")
    @Mapping(target = "credentials.email", source = "email")
    @Mapping(target = "credentials.password", source = "password")
    User signUpDTOToUser(SignUpRequestDTO signUpRequestDTO);
}