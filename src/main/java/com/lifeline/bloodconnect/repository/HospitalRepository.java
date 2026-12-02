package com.lifeline.bloodconnect.repository;

import com.lifeline.bloodconnect.entity.Hospital;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    List<Hospital> findAllByActiveTrue();
    Optional<Hospital> findByIdAndActiveTrue(Long id);
}
