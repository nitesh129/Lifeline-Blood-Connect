package com.lifeline.bloodconnect.util;

import java.time.LocalDate;

/** The donation cooldown rule, in one place. */
public final class DonorEligibility {

    public static final int COOLDOWN_DAYS = 90;

    private DonorEligibility() {
    }

    /** A donor whose last donation is on or before this date has completed the cooldown. */
    public static LocalDate cooldownCutoff(LocalDate today) {
        return today.minusDays(COOLDOWN_DAYS);
    }

    /** True if the donor never donated, or at least 90 full days have passed. */
    public static boolean isCooldownOver(LocalDate lastDonationDate, LocalDate today) {
        return lastDonationDate == null || !lastDonationDate.isAfter(cooldownCutoff(today));
    }
}