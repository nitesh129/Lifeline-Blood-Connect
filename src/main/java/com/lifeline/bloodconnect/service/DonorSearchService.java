package com.lifeline.bloodconnect.service;

import com.lifeline.bloodconnect.dto.response.DonorSearchResultDto;
import com.lifeline.bloodconnect.entity.Donor;
import com.lifeline.bloodconnect.entity.enums.BloodGroup;
import com.lifeline.bloodconnect.exception.BadRequestException;
import com.lifeline.bloodconnect.repository.DonorRepository;
import com.lifeline.bloodconnect.util.BloodCompatibility;
import com.lifeline.bloodconnect.util.DonorEligibility;
import com.lifeline.bloodconnect.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class DonorSearchService {

    static final double DEFAULT_RADIUS_KM = 10.0;
    static final double MAX_RADIUS_KM = 100.0;
    static final int DEFAULT_LIMIT = 20;
    static final int MAX_LIMIT = 50;

    /** Best first: exact blood group, then nearest, then the most experienced donor. */
    private static final Comparator<DonorSearchResultDto> RANKING =
            Comparator.comparing((DonorSearchResultDto r) -> !r.exactMatch())
                    .thenComparingDouble(r -> r.distanceKm() == null ? 0.0 : r.distanceKm())
                    .thenComparingInt(r -> -r.donationCount());

    private final DonorRepository donorRepository;

    private record Match(Donor donor, Double distanceKm) {}

    @Transactional(readOnly = true)
    public List<DonorSearchResultDto> search(BloodGroup bloodGroup, String city,
                                             Double latitude, Double longitude,
                                             Double radiusKm, Integer limit) {

        boolean byCoordinates = latitude != null || longitude != null;
        if (byCoordinates) {
            if (latitude == null || longitude == null) {
                throw new BadRequestException("Provide both latitude and longitude");
            }
            // written as !(in range) so that NaN is rejected too
            if (!(latitude >= -90 && latitude <= 90) || !(longitude >= -180 && longitude <= 180)) {
                throw new BadRequestException("Latitude must be between -90 and 90, longitude between -180 and 180");
            }
        } else if (city == null || city.isBlank()) {
            throw new BadRequestException("Provide either latitude and longitude, or a city");
        }

        double radius = radiusKm == null ? DEFAULT_RADIUS_KM : radiusKm;
        if (!(radius > 0 && radius <= MAX_RADIUS_KM)) {
            throw new BadRequestException("radiusKm must be greater than 0 and at most " + (int) MAX_RADIUS_KM);
        }
        int maxResults = limit == null ? DEFAULT_LIMIT : limit;
        if (maxResults < 1 || maxResults > MAX_LIMIT) {
            throw new BadRequestException("limit must be between 1 and " + MAX_LIMIT);
        }

        Set<BloodGroup> compatibleGroups = BloodCompatibility.compatibleDonorGroups(bloodGroup);
        LocalDate cutoff = DonorEligibility.cooldownCutoff(LocalDate.now());

        List<Donor> candidates;
        if (byCoordinates) {
            double latDelta = GeoUtils.latitudeDelta(radius);
            double lngDelta = GeoUtils.longitudeDelta(radius, latitude);
            candidates = donorRepository.findEligibleInBox(compatibleGroups, cutoff,
                    latitude - latDelta, latitude + latDelta,
                    longitude - lngDelta, longitude + lngDelta);
        } else {
            candidates = donorRepository.findEligibleInCity(compatibleGroups, cutoff, city.trim());
        }

        return candidates.stream()
                .map(donor -> new Match(donor, byCoordinates
                        ? GeoUtils.distanceKm(latitude, longitude, donor.getLatitude(), donor.getLongitude())
                        : null))
                .filter(match -> match.distanceKm() == null || match.distanceKm() <= radius)   // box -> exact circle
                .map(match -> toResult(match, bloodGroup))
                .sorted(RANKING)
                .limit(maxResults)
                .toList();
    }

    private static DonorSearchResultDto toResult(Match match, BloodGroup requested) {
        Donor donor = match.donor();
        Double rounded = match.distanceKm() == null ? null : Math.round(match.distanceKm() * 10.0) / 10.0;
        return new DonorSearchResultDto(donor.getId(), donor.getName(), donor.getBloodGroup(),
                donor.getCity(), donor.getBloodGroup() == requested, rounded, donor.getDonationCount());
    }
}