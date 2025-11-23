package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.dto.RefreshTokenDTO;
import com.nrifintech.training.backend.dto.UserDTO;
import com.nrifintech.training.backend.exception.InvalidRefreshTokenException;
import com.nrifintech.training.backend.exception.UserNotFoundException;
import com.nrifintech.training.backend.mapper.RefreshTokenMapper;
import com.nrifintech.training.backend.mapper.UserMapper;
import com.nrifintech.training.backend.model.RefreshToken;
import com.nrifintech.training.backend.repository.RefreshTokenRepository;
import com.nrifintech.training.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    @Value("${jwt.validity-mili-seconds.refresh-token}")
    private long REFRESH_TOKEN_EXPIRATION;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;
    private final RefreshTokenMapper refreshTokenMapper;
    private final UserMapper userMapper;

    public RefreshTokenDTO createRefreshToken(String email) throws UserNotFoundException {
        RefreshToken refreshToken = RefreshToken.builder()
                .token(UUID.randomUUID().toString())
                .user(userRepository.findUserByEmail(email).orElseThrow(UserNotFoundException::new))
                .expiry(Instant.now().plusMillis(REFRESH_TOKEN_EXPIRATION))
                .build();
        refreshTokenRepository.save(refreshToken);
        return refreshTokenMapper.toDTO(refreshToken);
    }

    public UserDTO validateRefreshToken(String token) throws InvalidRefreshTokenException {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(InvalidRefreshTokenException::new);
        return userMapper.toDTO(refreshToken.getUser());
    }

    @Transactional
    public void deleteRefreshToken(String token) throws InvalidRefreshTokenException {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(token).orElseThrow(InvalidRefreshTokenException::new);
        System.out.println(refreshToken);
        refreshTokenRepository.delete(refreshToken);
    }
}