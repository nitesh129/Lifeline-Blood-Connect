package com.lifeline.bloodconnect.service;

import com.lifeline.bloodconnect.dto.request.HospitalRegisterRequest;
import com.lifeline.bloodconnect.dto.request.HospitalUpdateRequest;
import com.lifeline.bloodconnect.dto.response.HospitalResponseDto;
import com.lifeline.bloodconnect.entity.Hospital;
import com.lifeline.bloodconnect.entity.User;
import com.lifeline.bloodconnect.entity.enums.Role;
import com.lifeline.bloodconnect.exception.DuplicateResourceException;
import com.lifeline.bloodconnect.exception.ResourceNotFoundException;
import com.lifeline.bloodconnect.repository.HospitalRepository;
import com.lifeline.bloodconnect.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public HospitalResponseDto register(HospitalRegisterRequest req) {
        if (userRepository.countByPhoneIncludingDeleted(req.phone()) > 0) {
            throw new DuplicateResourceException("Phone already registered: " + req.phone());
        }

        User user = new User();
        user.setPhone(req.phone());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole(Role.HOSPITAL);
        userRepository.save(user);

        Hospital hospital = new Hospital();
        hospital.setUser(user);
        hospital.setName(req.name());
        hospital.setCity(req.city());
        hospital.setAddress(req.address());
        hospital.setLatitude(req.latitude());
        hospital.setLongitude(req.longitude());

        return HospitalResponseDto.from(hospitalRepository.save(hospital));
    }

    @Transactional(readOnly = true)
    public List<HospitalResponseDto> getAll() {
        return hospitalRepository.findAll().stream().map(HospitalResponseDto::from).toList();
    }

    @Transactional(readOnly = true)
    public HospitalResponseDto getById(Long id) {
        return HospitalResponseDto.from(findActive(id));
    }

    @Transactional
    public HospitalResponseDto update(Long id, HospitalUpdateRequest req) {
        Hospital hospital = findActive(id);
        hospital.setName(req.name());
        hospital.setCity(req.city());
        hospital.setAddress(req.address());
        hospital.setLatitude(req.latitude());
        hospital.setLongitude(req.longitude());
        return HospitalResponseDto.from(hospital);
    }

    @Transactional
    public void delete(Long id) {
        Hospital hospital = findActive(id);
        userRepository.delete(hospital.getUser());   // becomes UPDATE users SET active = false
        hospitalRepository.delete(hospital);            // becomes UPDATE hospitals SET active = false
    }

    private Hospital findActive(Long id) {
        return hospitalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Hospital", id));
    }
}