package com.lifeline.bloodconnect.dto.response;

import com.lifeline.bloodconnect.entity.Hospital;

public record HospitalResponseDto(
        Long id,
        String name,
        String city,
        String address,
        Double latitude,
        Double longitude
) {
    public static HospitalResponseDto from(Hospital h) {
        return new HospitalResponseDto(h.getId(), h.getName(), h.getCity(), h.getAddress(),
                h.getLatitude(), h.getLongitude());
    }
}