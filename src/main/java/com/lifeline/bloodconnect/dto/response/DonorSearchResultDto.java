package com.lifeline.bloodconnect.dto.response;

import com.lifeline.bloodconnect.entity.enums.BloodGroup;

/**
 * What a hospital sees about a shortlisted donor. Deliberately NO phone number and NO exact
 * coordinates: contact only happens after the donor accepts a request (later days).
 */
public record DonorSearchResultDto(
        Long id,
        String name,
        BloodGroup bloodGroup,
        String city,
        boolean exactMatch,      // same blood group as requested (ranked before merely compatible ones)
        Double distanceKm,       // null when searching by city
        int donationCount
) {}