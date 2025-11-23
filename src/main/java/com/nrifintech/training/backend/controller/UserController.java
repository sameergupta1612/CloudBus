package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.ChangePasswordDTO;
import com.nrifintech.training.backend.dto.ResetPasswordDTO;
import com.nrifintech.training.backend.dto.UserDTO;
import com.nrifintech.training.backend.exception.*;
import com.nrifintech.training.backend.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
@RequiredArgsConstructor
public class UserController {
	private final UserService userService;

	@GetMapping
	protected ResponseEntity<UserDTO> getUser(HttpServletRequest request) throws UserNotFoundException {
		String email = request.getUserPrincipal().getName();
		return ResponseEntity.ok(userService.getUser(email));
	}

	@GetMapping("/email-exists")
	protected ResponseEntity<Boolean> emailExists(@RequestParam("email") String email) {
		return ResponseEntity.ok(userService.emailExists(email));
	}

	@GetMapping("/forget-password")
	protected ResponseEntity<String> forgotPassword(@RequestParam("email") String email) throws UserNotFoundException {
		userService.forgetPassword(email);
		return ResponseEntity.ok("OTP sent to your email");
	}
	
	@GetMapping("/change-profile-picture")
	protected ResponseEntity<String> changeProfilePicture(@RequestParam("url") String url, HttpServletRequest request) throws UserNotFoundException {
		String email = request.getUserPrincipal().getName();
		userService.changeProfilePicture(email, url);
		return ResponseEntity.ok("Your profile picture has been updated");
	}
	
	@PostMapping("/change-password")
	protected ResponseEntity<String> changePassword(@RequestBody ChangePasswordDTO changePasswordDTO, HttpServletRequest request)
			throws UserNotFoundException, PasswordMismatchException, PasswordMatchException {
		String email = request.getUserPrincipal().getName();
		userService.changePassword(email, changePasswordDTO);
		return ResponseEntity.ok("Password changed successfully.");
	}

	@PostMapping("/reset-password")
	protected ResponseEntity<String> resetPassword(
			@RequestBody ResetPasswordDTO resetPasswordDTO
	) throws UserNotFoundException, PasswordMatchException, InvalidOTPException, OTPExpiredException {
		userService.resetPassword(resetPasswordDTO);
		return ResponseEntity.ok("Password reset successfully");
	}
}
