package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.dto.AuthenticationResponseDTO;
import com.nrifintech.training.backend.dto.SignInRequestDTO;
import com.nrifintech.training.backend.dto.SignUpRequestDTO;
import com.nrifintech.training.backend.dto.UserDTO;
import com.nrifintech.training.backend.exception.EmailAlreadyExistsException;
import com.nrifintech.training.backend.exception.InvalidCredentialsException;
import com.nrifintech.training.backend.exception.UserNotFoundException;
import com.nrifintech.training.backend.mapper.SignUpDTOUserMapper;
import com.nrifintech.training.backend.mapper.UserMapper;
import com.nrifintech.training.backend.model.User;
import com.nrifintech.training.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final JWTService jwtService;
    private final AuthenticationManager authenticationManager;
    private final SignUpDTOUserMapper signUpDTOUserMapper;
    private final UserMapper userMapper;

    public AuthenticationResponseDTO register(SignUpRequestDTO signUpRequestDTO) throws EmailAlreadyExistsException {
        User user = signUpDTOUserMapper.signUpDTOToUser(signUpRequestDTO);
        if (userRepository.existsByEmail(signUpRequestDTO.getEmail())) {
             throw new EmailAlreadyExistsException();
        }
        user.getCredentials().setPassword(passwordEncoder.encode(signUpRequestDTO.getPassword()));
        userRepository.save(user);
        String token = jwtService.generateToken(user);
        return AuthenticationResponseDTO
                .builder()
                .token(token)
                .user(userMapper.toDTO(user))
                .build();
    }

    public AuthenticationResponseDTO authenticate(SignInRequestDTO signInRequestDTO) throws InvalidCredentialsException {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            signInRequestDTO.getEmail(),
                            signInRequestDTO.getPassword()
                    )
            );
            User user = userRepository.findUserByEmail(signInRequestDTO.getEmail()).orElseThrow();
            String token = jwtService.generateToken(user);
            return AuthenticationResponseDTO
                    .builder()
                    .token(token)
                    .user(userMapper.toDTO(user))
                    .build();
        } catch (Exception e) {
            throw new InvalidCredentialsException();
        }
    }

    public String refreshToken(UserDTO userDTO) throws UserNotFoundException {
        User user = userRepository.findUserByEmail(userDTO.getEmail()).orElseThrow(UserNotFoundException::new);
        return jwtService.generateToken(user);
    }
}
