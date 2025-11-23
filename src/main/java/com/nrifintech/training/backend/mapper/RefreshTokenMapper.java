package com.nrifintech.training.backend.mapper;

import com.nrifintech.training.backend.dto.RefreshTokenDTO;
import com.nrifintech.training.backend.model.RefreshToken;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RefreshTokenMapper {
    RefreshToken toEntity(RefreshTokenDTO refreshTokenDTO);
    RefreshTokenDTO toDTO(RefreshToken refreshToken);
}
