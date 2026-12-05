package com.lifeline.bloodconnect.controller;

import com.lifeline.bloodconnect.dto.request.DonorRegisterRequest;
import com.lifeline.bloodconnect.dto.request.HospitalRegisterRequest;
import com.lifeline.bloodconnect.dto.request.LoginRequest;
import com.lifeline.bloodconnect.dto.response.AuthResponse;
import com.lifeline.bloodconnect.dto.response.DonorResponseDto;
import com.lifeline.bloodconnect.dto.response.HospitalResponseDto;
import com.lifeline.bloodconnect.service.AuthService;
import com.lifeline.bloodconnect.service.DonorService;
import com.lifeline.bloodconnect.service.HospitalService;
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

    @PostMapping("/register/donor")
    public ResponseEntity<DonorResponseDto> registerDonor(@Valid @RequestBody DonorRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(donorService.register(request));
    }

    @PostMapping("/register/hospital")
    public ResponseEntity<HospitalResponseDto> registerHospital(@Valid @RequestBody HospitalRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hospitalService.register(request));
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}