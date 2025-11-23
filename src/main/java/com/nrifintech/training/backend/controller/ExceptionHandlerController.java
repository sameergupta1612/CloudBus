package com.nrifintech.training.backend.controller;

import com.nrifintech.training.backend.dto.ErrorDTO;
import com.nrifintech.training.backend.exception.*;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Date;

@RestController
@RestControllerAdvice
public class ExceptionHandlerController {
    @ExceptionHandler(value = InvalidCredentialsException.class)
    protected ResponseEntity<ErrorDTO> handleInvalidCredentialsException(InvalidCredentialsException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(value = UserNotFoundException.class)
    protected ResponseEntity<ErrorDTO> handleUserNotFoundException(UserNotFoundException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = EmailAlreadyExistsException.class)
    protected ResponseEntity<ErrorDTO> handleEmailAlreadyExistsException(EmailAlreadyExistsException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = VehicleNotFoundException.class)
    protected ResponseEntity<ErrorDTO> handleVehicleNotFoundException(VehicleNotFoundException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message("Vehicle not found")
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = SlotNotFoundException.class)
    protected ResponseEntity<ErrorDTO> handleSlotNotFoundException(SlotNotFoundException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message("Slot not found")
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = BusStopNotFoundException.class)
    protected ResponseEntity<ErrorDTO> handleBusStopNotFoundException(BusStopNotFoundException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = InvalidSeatCountException.class)
    protected ResponseEntity<ErrorDTO> handleInvalidSeatCountException(InvalidSeatCountException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = BookingNotFoundException.class)
    protected ResponseEntity<ErrorDTO> handleBookingNotFoundException(BookingNotFoundException e) {
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = BookingWindowClosed.class)
    protected ResponseEntity<ErrorDTO> handleBookingWindowClosed(BookingWindowClosed e) {
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = CancellationWindowClosed.class)
    protected ResponseEntity<ErrorDTO> handleCancellationWindowClosed(CancellationWindowClosed e) {
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = PasswordMismatchException.class)
    protected ResponseEntity<ErrorDTO> handlePasswordMismatchException(PasswordMismatchException e) {
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = PasswordMatchException.class)
    protected ResponseEntity<ErrorDTO> handlePasswordMatchException(PasswordMatchException e) {
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = BookingAlreadyCancelledException.class)
    protected ResponseEntity<ErrorDTO> handleBookingAlreadyCancelledException(BookingAlreadyCancelledException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = InvalidOTPException.class)
    protected ResponseEntity<ErrorDTO> handleInvalidOTPException(InvalidOTPException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = RouteNotFoundException.class)
    protected ResponseEntity<ErrorDTO> handleRouteNotFoundException(RouteNotFoundException e) {
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(value = BusStopNotAvailableOnRouteException.class)
    protected ResponseEntity<ErrorDTO> handleBusStopNotAvailableOnRouteException(BusStopNotAvailableOnRouteException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = BusStopAlreadyExistsException.class)
    protected ResponseEntity<ErrorDTO> handleBusStopAlreadyExistsException(BusStopAlreadyExistsException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = BusStopInactiveException.class)
    protected ResponseEntity<ErrorDTO> handleBusStopInactiveException(BusStopInactiveException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = SlotInactiveException.class)
    protected ResponseEntity<ErrorDTO> handleSlotInactiveException(SlotInactiveException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = EmailNotSentException.class)
    protected ResponseEntity<ErrorDTO> handleEmailNotSentException(SeatUnavailableException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = InvalidBoardingUnboardingException.class)
    protected ResponseEntity<ErrorDTO> handleInvalidBoardingUnboardingException(InvalidBoardingUnboardingException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = SeatUnavailableException.class)
    protected ResponseEntity<ErrorDTO> handleSeatUnavailableException(SeatUnavailableException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(value = OTPExpiredException.class)
    protected ResponseEntity<ErrorDTO> handleExpiredOTPException(OTPExpiredException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(value = InvalidRefreshTokenException.class)
    protected ResponseEntity<ErrorDTO> handleInvalidRefreshTokenException(InvalidRefreshTokenException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message(e.getMessage())
                        .timestamp(new Date())
                        .build(),
                HttpStatus.NOT_ACCEPTABLE);
    }

    @ExceptionHandler(value = ExpiredJwtException.class)
    protected ResponseEntity<ErrorDTO> handleExpiredJwtException(ExpiredJwtException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message("Expired JWT")
                        .timestamp(new Date())
                        .build(),
                HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(value = SignatureException.class)
    protected ResponseEntity<ErrorDTO> handleSignatureException(SignatureException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message("Invalid Signature")
                        .timestamp(new Date())
                        .build(),
                HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(value = MalformedJwtException.class)
    protected ResponseEntity<ErrorDTO> handleMalformedJwtException(MalformedJwtException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message("Malformed JWT Token Signature")
                        .timestamp(new Date())
                        .build(),
                HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(value = RuntimeException.class)
    protected ResponseEntity<ErrorDTO> handleRuntimeException(RuntimeException e) {
        e.printStackTrace();
        System.err.println(e.getMessage());
        return new ResponseEntity<>(
                ErrorDTO
                        .builder()
                        .message("Internal Server Error")
                        .timestamp(new Date())
                        .build(),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }
}