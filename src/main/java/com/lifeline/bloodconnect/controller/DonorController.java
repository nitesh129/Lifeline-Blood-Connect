package com.lifeline.bloodconnect.controller;

import com.lifeline.bloodconnect.dto.request.DonorRegisterRequest;
import com.lifeline.bloodconnect.dto.request.DonorUpdateRequest;
import com.lifeline.bloodconnect.dto.response.DonorResponseDto;
import com.lifeline.bloodconnect.service.DonorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donors")
@RequiredArgsConstructor

public class DonorController {

    private final DonorService donorService;

    @PostMapping
    public ResponseEntity<DonorResponseDto> register(@Valid @RequestBody DonorRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(donorService.register(request));
    }

    @GetMapping
    public List<DonorResponseDto> getAll() {
        return donorService.getAll();
    }

    @GetMapping("/{id}")
    public DonorResponseDto getById(@PathVariable Long id) {
        return donorService.getById(id);
    }

    @PutMapping("/{id}")
    public DonorResponseDto update(@PathVariable Long id, @Valid @RequestBody DonorUpdateRequest request) {
        return donorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        donorService.delete(id);
    }
}