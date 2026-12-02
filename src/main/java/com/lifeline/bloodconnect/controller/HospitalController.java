package com.lifeline.bloodconnect.controller;

import com.lifeline.bloodconnect.dto.request.HospitalRegisterRequest;
import com.lifeline.bloodconnect.dto.request.HospitalUpdateRequest;
import com.lifeline.bloodconnect.dto.response.HospitalResponseDto;
import com.lifeline.bloodconnect.service.HospitalService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/hospitals")
@RequiredArgsConstructor
public class HospitalController {

    private final HospitalService hospitalService;

    @PostMapping
    public ResponseEntity<HospitalResponseDto> register(@Valid @RequestBody HospitalRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hospitalService.register(request));
    }

    @GetMapping
    public List<HospitalResponseDto> getAll() {
        return hospitalService.getAll();
    }

    @GetMapping("/{id}")
    public HospitalResponseDto getById(@PathVariable Long id) {
        return hospitalService.getById(id);
    }

    @PutMapping("/{id}")
    public HospitalResponseDto update(@PathVariable Long id, @Valid @RequestBody HospitalUpdateRequest request) {
        return hospitalService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        hospitalService.delete(id);
    }
}