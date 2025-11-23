package com.nrifintech.training.backend.service;

import com.nrifintech.training.backend.dto.ChangePasswordDTO;
import com.nrifintech.training.backend.dto.ResetPasswordDTO;
import com.nrifintech.training.backend.dto.UserDTO;
import com.nrifintech.training.backend.exception.*;
import com.nrifintech.training.backend.mapper.UserMapper;
import com.nrifintech.training.backend.model.OTPType;
import com.nrifintech.training.backend.model.User;
import com.nrifintech.training.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final OtpService otpService;

    public UserDTO getUser(String email) throws UserNotFoundException {
        User user = userRepository.findUserByEmail(email).orElseThrow(UserNotFoundException::new);
        return userMapper.toDTO(user);
    }
    
    public UserDTO getUserByPNR(String pnr) throws UserNotFoundException {
        User user = userRepository.findUserByPnr(pnr).orElseThrow(UserNotFoundException::new);
        return userMapper.toDTO(user);
    }

    public void forgetPassword(String email) throws UserNotFoundException {
        otpService.sendOTP(email, OTPType.FORGET_PASSWORD);
    }

    public void changePassword(String email, ChangePasswordDTO changePasswordDTO) throws UserNotFoundException, PasswordMismatchException, PasswordMatchException{
    	String currentPassword = changePasswordDTO.getCurrentPassword();
    	String newPassword = changePasswordDTO.getNewPassword();
        User user = userRepository.findUserByEmail(email).orElseThrow(UserNotFoundException::new);
        
        if (!passwordEncoder.matches(currentPassword, user.getCredentials().getPassword())) {
            throw new PasswordMismatchException();
        }
        if (currentPassword.equals(newPassword)) {
        	throw new PasswordMatchException();
        }
        user.getCredentials().setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public void resetPassword(ResetPasswordDTO resetPasswordDTO) throws UserNotFoundException, InvalidOTPException, OTPExpiredException, PasswordMatchException {
        User user = userRepository.findUserByEmail(resetPasswordDTO.getEmail()).orElseThrow(UserNotFoundException::new);
        if (!passwordEncoder.matches(resetPasswordDTO.getPassword(), user.getCredentials().getPassword())) {
            otpService.validateOTP(resetPasswordDTO.getEmail(), resetPasswordDTO.getToken(), OTPType.FORGET_PASSWORD);
            user.getCredentials().setPassword(passwordEncoder.encode(resetPasswordDTO.getPassword()));
            userRepository.save(user);
        } else {
            throw new PasswordMatchException();
        }
    }

    public Boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

	public void changeProfilePicture(String email, String imageURL) throws UserNotFoundException {
		User user = userRepository.findUserByEmail(email).orElseThrow(UserNotFoundException::new);
		user.setProfileURL(imageURL);
		userRepository.save(user);
	}
}
