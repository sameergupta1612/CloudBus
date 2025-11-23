package com.nrifintech.training.backend.mapper;

import com.nrifintech.training.backend.dto.NameDTO;
import com.nrifintech.training.backend.model.Name;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NameMapper {
    Name toEntity(NameDTO nameDTO);
    NameDTO toDTO(Name name);
}
