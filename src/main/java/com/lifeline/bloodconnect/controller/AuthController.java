package com.lifeline.bloodconnect.controller;

//import com.lifeline.bloodconnect.dto.*;
//import com.lifeline.bloodconnect.dto.request.*;
import com.lifeline.bloodconnect.dto.request.*;
import com.lifeline.bloodconnect.dto.response.AuthResponse;
import com.lifeline.bloodconnect.dto.response.DonorResponseDto;
import com.lifeline.bloodconnect.dto.response.HospitalResponseDto;
import com.lifeline.bloodconnect.dto.response.MessageResponse;
import com.lifeline.bloodconnect.service.AuthService;
import com.lifeline.bloodconnect.service.DonorService;
import com.lifeline.bloodconnect.service.HospitalService;
import com.lifeline.bloodconnect.service.OtpService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final DonorService donorService;
    private final HospitalService hospitalService;
    private final OtpService otpService;

    @PostMapping("/register/donor")
    public ResponseEntity<DonorResponseDto> registerDonor(@Valid @RequestBody DonorRegisterRequest request) {
        DonorResponseDto donor = donorService.register(request); // after registering the donor, send OTP to the provided phone number to  check is donor eligible and a real entity
        otpService.sendOtp(request.phone());
        return ResponseEntity.status(HttpStatus.CREATED).body(donor);
    }

    @PostMapping("/register/hospital")
    public ResponseEntity<HospitalResponseDto> registerHospital(@Valid @RequestBody HospitalRegisterRequest request) {
        HospitalResponseDto hospital = hospitalService.register(request);
        otpService.sendOtp(request.phone());
        return ResponseEntity.status(HttpStatus.CREATED).body(hospital);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/otp/send")
    public MessageResponse sendOtp(@Valid @RequestBody OtpSendRequest request) {
        otpService.sendOtp(request.phone());
        return new MessageResponse("If this number is registered and not yet verified, an OTP has been sent.");
    }

    @PostMapping("/otp/verify")
    public MessageResponse verifyOtp(@Valid @RequestBody OtpVerifyRequest request) {
        otpService.verifyOtp(request.phone(), request.otp());
        return new MessageResponse("Phone verified. You can now log in.");
    }

    @PostMapping("/forgot-password")
    public MessageResponse forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        otpService.sendPasswordResetOtp(request.phone());
        return new MessageResponse("If this number is registered, an OTP has been sent.");
    }

    @PostMapping("/reset-password")
    public MessageResponse resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        otpService.resetPassword(request.phone(), request.otp(), request.newPassword());
        return new MessageResponse("Password updated. You can now log in with your new password.");
    }
}