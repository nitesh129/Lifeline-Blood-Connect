package com.lifeline.bloodconnect.repository;

import com.lifeline.bloodconnect.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByPhone(String phone);   // login lookups now skip deleted accounts automatically

    @Query(value = "SELECT COUNT(1) FROM users WHERE phone = :phone", nativeQuery = true)
    long countByPhoneIncludingDeleted(@Param("phone") String phone);
}

