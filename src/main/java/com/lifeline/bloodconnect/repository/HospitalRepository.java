package com.lifeline.bloodconnect.repository;

import com.lifeline.bloodconnect.entity.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalRepository extends JpaRepository<Hospital, Long> {}
