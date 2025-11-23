package com.nrifintech.training.backend.mapper;

import com.nrifintech.training.backend.dto.UserDTO;
import com.nrifintech.training.backend.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {NameMapper.class})
public interface UserMapper {
    @Mapping(target = "credentials.email", source = "email")
    @Mapping(target = "credentials.password", ignore = true)
    User toEntity(UserDTO userDTO);

    @Mapping(target = "email", source = "credentials.email")
    UserDTO toDTO(User user);
}
