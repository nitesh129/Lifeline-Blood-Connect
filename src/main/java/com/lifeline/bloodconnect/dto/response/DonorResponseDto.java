package com.lifeline.bloodconnect.dto.response;

import com.lifeline.bloodconnect.entity.Donor;
import com.lifeline.bloodconnect.entity.enums.BloodGroup;
import java.time.LocalDate;

public record DonorResponseDto(
        Long id,
        String name,
        BloodGroup bloodGroup,
        String city,
        Double latitude,
        Double longitude,
        LocalDate lastDonationDate,
        int donationCount,
        boolean available
) {
    public static DonorResponseDto from(Donor d) {
        return new DonorResponseDto(d.getId(), d.getName(), d.getBloodGroup(), d.getCity(),
                d.getLatitude(), d.getLongitude(), d.getLastDonationDate(),
                d.getDonationCount(), d.isAvailable());
    }
}