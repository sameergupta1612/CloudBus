package com.nrifintech.training.backend.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum OTPType {
	FORGET_PASSWORD("FORGET_PASSWORD");
	private final String otpType;
}
