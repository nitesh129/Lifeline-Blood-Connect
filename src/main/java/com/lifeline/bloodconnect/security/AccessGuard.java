package com.lifeline.bloodconnect.security;

import com.lifeline.bloodconnect.repository.DonorRepository;
import com.lifeline.bloodconnect.repository.HospitalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("guard")
@RequiredArgsConstructor
public class AccessGuard {

    private final DonorRepository donorRepository;
    private final HospitalRepository hospitalRepository;

    public boolean isDonorOwner(Long donorId, Authentication authentication) {
        return authentication != null
                && authentication.getPrincipal() instanceof UserDetailsImpl user
                && donorRepository.existsByIdAndUserId(donorId, user.getId());
    }

    public boolean isHospitalOwner(Long hospitalId, Authentication authentication) {
        return authentication != null
                && authentication.getPrincipal() instanceof UserDetailsImpl user
                && hospitalRepository.existsByIdAndUserId(hospitalId, user.getId());
    }
}