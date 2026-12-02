package com.lifeline.bloodconnect.service;

import com.lifeline.bloodconnect.dto.request.DonorRegisterRequest;
import com.lifeline.bloodconnect.dto.request.DonorUpdateRequest;
import com.lifeline.bloodconnect.dto.response.DonorResponseDto;
import com.lifeline.bloodconnect.entity.Donor;
import com.lifeline.bloodconnect.entity.User;
import com.lifeline.bloodconnect.entity.enums.Role;
import com.lifeline.bloodconnect.exception.DuplicateResourceException;
import com.lifeline.bloodconnect.exception.ResourceNotFoundException;
import com.lifeline.bloodconnect.repository.DonorRepository;
import com.lifeline.bloodconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DonorService {

    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public DonorResponseDto register(DonorRegisterRequest req) {
        if (userRepository.existsByPhone(req.phone())) {
            throw new DuplicateResourceException("Phone already registered: " + req.phone());
        }

        User user = new User();
        user.setPhone(req.phone());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(Role.DONOR);
        userRepository.save(user);

        Donor donor = new Donor();
        donor.setUser(user);
        donor.setName(req.name());
        donor.setBloodGroup(req.bloodGroup());
        donor.setCity(req.city());
        donor.setLatitude(req.latitude());
        donor.setLongitude(req.longitude());
        donor.setLastDonationDate(req.lastDonationDate());

        return DonorResponseDto.from(donorRepository.save(donor));
    }

    @Transactional(readOnly = true)
    public List<DonorResponseDto> getAll() {
        return donorRepository.findAllByActiveTrue().stream().map(DonorResponseDto::from).toList();
    }

    @Transactional(readOnly = true)
    public DonorResponseDto getById(Long id) {
        return DonorResponseDto.from(
                donorRepository.findByIdAndActiveTrue(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Donor not found",id))
        );
    }

    @Transactional
    public DonorResponseDto update(Long id, DonorUpdateRequest req) {
        Donor donor = findActive(id);
        donor.setName(req.name());
        donor.setCity(req.city());
        donor.setLatitude(req.latitude());
        donor.setLongitude(req.longitude());
        donor.setAvailable(req.available());
        return DonorResponseDto.from(donor); // no save() needed: dirty checking flushes at commit
    }

    @Transactional
    public void delete(Long id) {
        Donor donor = findActive(id);
        donor.setActive(false);              // soft delete: the row stays
        donor.getUser().setActive(false);
    }

    private Donor findActive(Long id) {
        return donorRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donor", id));
    }
}