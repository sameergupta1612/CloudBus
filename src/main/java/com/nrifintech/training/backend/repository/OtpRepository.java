package com.nrifintech.training.backend.repository;

import com.nrifintech.training.backend.model.OTP;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


public interface OtpRepository extends JpaRepository<OTP, Long> {
	@Query("select otp from OTP otp where otp.user.credentials.email=:email")
	Optional<OTP> findByEmail(@Param("email") String email);
}
