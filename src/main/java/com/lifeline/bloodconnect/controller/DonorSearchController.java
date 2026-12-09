package com.lifeline.bloodconnect.controller;

import com.lifeline.bloodconnect.dto.response.DonorSearchResultDto;
import com.lifeline.bloodconnect.entity.enums.BloodGroup;
import com.lifeline.bloodconnect.service.DonorSearchService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/donors/search")
@RequiredArgsConstructor
public class DonorSearchController {

    private final DonorSearchService donorSearchService;

    /**
     * Location is given EITHER as latitude+longitude (with optional radiusKm), OR as a city.
     * If both are sent, coordinates win.
     */
    @GetMapping
    @PreAuthorize("hasRole('HOSPITAL')")
    public List<DonorSearchResultDto> search(@RequestParam BloodGroup bloodGroup,
                                             @RequestParam(required = false) String city,
                                             @RequestParam(required = false) Double latitude,
                                             @RequestParam(required = false) Double longitude,
                                             @RequestParam(required = false) Double radiusKm,
                                             @RequestParam(required = false) Integer limit) {
        return donorSearchService.search(bloodGroup, city, latitude, longitude, radiusKm, limit);
    }
}