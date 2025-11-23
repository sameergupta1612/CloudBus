package com.nrifintech.training.backend.service;

import java.time.Instant;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import com.nrifintech.training.backend.exception.InvalidOTPException;
import com.nrifintech.training.backend.exception.OTPExpiredException;
import com.nrifintech.training.backend.exception.UserNotFoundException;
import com.nrifintech.training.backend.model.OTP;
import com.nrifintech.training.backend.model.OTPType;
import com.nrifintech.training.backend.model.User;
import com.nrifintech.training.backend.repository.OtpRepository;
import com.nrifintech.training.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OtpService {
    @Value("${otp.forget-password.validity-mili-seconds}")
    private Long FORGET_PASSWORD_OTP_VALIDITY;
    @Value("${otp.token.validity-mili-seconds}")
    private Long TOKEN_VALIDITY;
    private final OtpRepository otpRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public void sendOTP(String email, OTPType type) throws UserNotFoundException {
        switch (type) {
            case FORGET_PASSWORD:
                String otp = generateOTP();
                createForgetPasswordOTP(email, otp);
                emailService.sendOtpEmail(email, otp);
                break;
            default:
                throw new IllegalArgumentException("Invalid OTP type");
        }
    }

    public String verifyOTP(String email, String otp, OTPType type) throws OTPExpiredException, InvalidOTPException {
        Optional<OTP> otpOptional = otpRepository.findByEmail(email);
        if (otpOptional.isPresent()) {
            OTP otpEntity = otpOptional.get();
            if (otpEntity.getOtp().equals(otp)) {
                if (otpEntity.getExpiry().isBefore(Instant.now())) {
                    otpRepository.delete(otpEntity);
                    throw new OTPExpiredException();
                } else if (!otpEntity.getOtpType().equals(type) || !otpEntity.getOtp().equals(otp)) {
                    throw new InvalidOTPException();
                }
                otpEntity.setToken(UUID.randomUUID());
                otpEntity.setTokenExpiry(Instant.now().plusMillis(TOKEN_VALIDITY));
                otpRepository.save(otpEntity);
                return otpEntity.getToken().toString();
            }
        }
        throw new InvalidOTPException();
    }

    public void validateOTP(String email, String token, OTPType type) throws InvalidOTPException, OTPExpiredException {
        Optional<OTP> otpOptional = otpRepository.findByEmail(email);
        if (otpOptional.isPresent()) {
            OTP otpEntity = otpOptional.get();
            if (!otpEntity.getOtpType().equals(type) || !otpEntity.getToken().toString().equals(token)) {
                throw new InvalidOTPException();
            }
            if (otpEntity.getTokenExpiry().isBefore(Instant.now())) {
                otpRepository.delete(otpEntity);
                throw new OTPExpiredException();
            }
            if (otpEntity.getToken().toString().equals(token)) {
                otpRepository.delete(otpEntity);
            }
        } else {
            throw new InvalidOTPException();
        }
    }

    private String generateOTP() {
        Random random = new Random();
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

    private void createForgetPasswordOTP(String email, String otp) throws UserNotFoundException {
        Optional<OTP> existingOTP = otpRepository.findByEmail(email);
        if (existingOTP.isPresent()) {
            existingOTP.get().setOtp(otp);
            existingOTP.get().setExpiry(Instant.now().plusMillis(FORGET_PASSWORD_OTP_VALIDITY));
            existingOTP.get().setToken(null);
            existingOTP.get().setTokenExpiry(null);
            otpRepository.save(existingOTP.get());
        } else {
            User user = userRepository.findUserByEmail(email).orElseThrow(UserNotFoundException::new);
            OTP newOTP = OTP.builder()
                    .otp(otp)
                    .otpType(OTPType.FORGET_PASSWORD)
                    .user(user)
                    .expiry(Instant.now().plusMillis(FORGET_PASSWORD_OTP_VALIDITY))
                    .build();
            otpRepository.save(newOTP);
        }
    }
}
