package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.AuthenticationResponseDTO;
import com.nrifintech.training.backend.dto.SignInRequestDTO;
import com.nrifintech.training.backend.dto.SignUpRequestDTO;
import com.nrifintech.training.backend.dto.UserDTO;
import com.nrifintech.training.backend.exception.EmailAlreadyExistsException;
import com.nrifintech.training.backend.exception.InvalidCredentialsException;
import com.nrifintech.training.backend.exception.InvalidRefreshTokenException;
import com.nrifintech.training.backend.exception.UserNotFoundException;
import com.nrifintech.training.backend.service.AuthenticationService;
import com.nrifintech.training.backend.service.RefreshTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication Controller", description = "Controller for authentication")
public class AuthenticationController {
    @Value("${jwt.validity-mili-seconds.refresh-token}")
    private long REFRESH_TOKEN_EXPIRATION;
    private final AuthenticationService authenticationService;
    private final RefreshTokenService refreshTokenService;

    @Operation(
            summary = "Sign Up",
            description = "Sign Up endpoint",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sign Up successful"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad Request")
            }
    )
    @PostMapping("/signup")
    protected ResponseEntity<AuthenticationResponseDTO> signUp(@RequestBody SignUpRequestDTO signUpRequestDTO, HttpServletResponse response) throws UserNotFoundException, EmailAlreadyExistsException {
        AuthenticationResponseDTO authenticationResponseDTO = authenticationService.register(signUpRequestDTO);
        response.addCookie(createRefreshTokenCookie(signUpRequestDTO.getEmail()));
        return ResponseEntity.ok(authenticationResponseDTO);
    }

    @Operation(
            summary = "Sign In",
            description = "Sign In endpoint",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sign In successful"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad Request"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @PostMapping("/signin")
    protected ResponseEntity<AuthenticationResponseDTO> signIn(@RequestBody SignInRequestDTO signInRequestDTO, HttpServletResponse response) throws InvalidCredentialsException, UserNotFoundException {
        AuthenticationResponseDTO authenticationResponseDTO = authenticationService.authenticate(signInRequestDTO);
        response.addCookie(createRefreshTokenCookie(signInRequestDTO.getEmail()));
        return ResponseEntity.ok(authenticationResponseDTO);
    }

    @Operation(
            summary = "Refresh Token",
            description = "Refresh Token endpoint",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Refresh Token successful"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad Request"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "401", description = "Unauthorized")
            }
    )
    @GetMapping("/refresh-token")
    protected ResponseEntity<String> refreshToken(@CookieValue(value = "refresh_token") String refreshToken) throws UserNotFoundException, InvalidRefreshTokenException {
        System.out.println(refreshToken);
        UserDTO userDTO = refreshTokenService.validateRefreshToken(refreshToken);
        return ResponseEntity.ok(authenticationService.refreshToken(userDTO));
    }

    @Operation(
            summary = "Sign Out",
            description = "Sign Out endpoint",
            responses = {
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Sign Out successful"),
                    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Bad Request")
            }
    )
    @GetMapping("/signout")
    protected ResponseEntity<String> signOut(@CookieValue(value = "refresh_token") String refreshToken) throws InvalidRefreshTokenException {
        refreshTokenService.deleteRefreshToken(refreshToken);
        return ResponseEntity.ok("Signed out successfully");
    }

    private Cookie createRefreshTokenCookie(String email) throws UserNotFoundException {
        Cookie cookie = new Cookie("refresh_token", refreshTokenService.createRefreshToken(email).getToken());
        cookie.setDomain("");
        cookie.setHttpOnly(true);
        cookie.setMaxAge((int)REFRESH_TOKEN_EXPIRATION);
        cookie.setPath("/");
        cookie.setSecure(true);
        cookie.setAttribute("SameSite", "None");
        return cookie;
    }
}
