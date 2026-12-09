package com.lifeline.bloodconnect.repository;

import com.lifeline.bloodconnect.entity.Donor;
import com.lifeline.bloodconnect.entity.enums.BloodGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface DonorRepository extends JpaRepository<Donor, Long> {

    boolean existsByIdAndUserId(Long id, Long userId);

    /**
     * Eligible = compatible blood group, available, phone verified, and either never donated or
     * last donated on/before the cooldown cutoff. Soft-deleted donors are excluded automatically
     * by @SQLRestriction on the entity.
     */
    @Query("""
            select d from Donor d
            where d.bloodGroup in :groups
              and d.available = true
              and d.user.phoneVerified = true
              and (d.lastDonationDate is null or d.lastDonationDate <= :cutoff)
              and lower(d.city) = lower(:city)
            """)
    List<Donor> findEligibleInCity(@Param("groups") Collection<BloodGroup> groups,
                                   @Param("cutoff") LocalDate cutoff,
                                   @Param("city") String city);

    /** Same eligibility rules, narrowed to a latitude/longitude bounding box (exact distance is checked in Java). */
    @Query("""
            select d from Donor d
            where d.bloodGroup in :groups
              and d.available = true
              and d.user.phoneVerified = true
              and (d.lastDonationDate is null or d.lastDonationDate <= :cutoff)
              and d.latitude between :minLat and :maxLat
              and d.longitude between :minLng and :maxLng
            """)
    List<Donor> findEligibleInBox(@Param("groups") Collection<BloodGroup> groups,
                                  @Param("cutoff") LocalDate cutoff,
                                  @Param("minLat") double minLat,
                                  @Param("maxLat") double maxLat,
                                  @Param("minLng") double minLng,
                                  @Param("maxLng") double maxLng);
}