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
        // in register():
        if (userRepository.countByPhoneIncludingDeleted(req.phone()) > 0) {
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
        // in getAll():
        return donorRepository.findAll().stream().map(DonorResponseDto::from).toList();
    }

    @Transactional(readOnly = true)
    public DonorResponseDto getById(Long id) {
        // in getById():
        return DonorResponseDto.from(findActive(id));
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
        userRepository.delete(donor.getUser());   // becomes UPDATE users SET active = false
        donorRepository.delete(donor);            // becomes UPDATE donors SET active = false
    }

    // findActive():
    private Donor findActive(Long id) {
        return donorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donor", id));
    }

}