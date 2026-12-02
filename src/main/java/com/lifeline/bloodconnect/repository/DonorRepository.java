package com.lifeline.bloodconnect.repository;

import com.lifeline.bloodconnect.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DonorRepository extends JpaRepository<Donor, Long> {
    List<Donor> findAllByActiveTrue();
    Optional<Donor> findByIdAndActiveTrue(Long id);
}
