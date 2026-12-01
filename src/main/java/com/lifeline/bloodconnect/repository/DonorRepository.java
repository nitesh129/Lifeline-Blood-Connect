package com.lifeline.bloodconnect.repository;

import com.lifeline.bloodconnect.entity.Donor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DonorRepository extends JpaRepository<Donor, Long> {}
