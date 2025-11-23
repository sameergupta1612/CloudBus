package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.exception.OTPExpiredException;
import com.nrifintech.training.backend.model.OTPType;
import com.nrifintech.training.backend.service.OtpService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.nrifintech.training.backend.exception.InvalidOTPException;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/otp")
@RequiredArgsConstructor
public class OtpController {
	private final OtpService otpService;

	@GetMapping("/verify/forget-password")
	protected ResponseEntity<String> verifyOtp(
			@RequestParam("email") String email,
			@RequestParam("otp") String otp
	) throws InvalidOTPException, OTPExpiredException {
		System.out.println("email: " + email + " otp: " + otp);
		String token = otpService.verifyOTP(email, otp, OTPType.FORGET_PASSWORD);
		return ResponseEntity.ok(token);
	}
}
