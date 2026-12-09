package com.lifeline.bloodconnect.util;

import com.lifeline.bloodconnect.entity.enums.BloodGroup;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.lifeline.bloodconnect.entity.enums.BloodGroup.*;

/**
 * Red-cell compatibility: which donor blood groups can give to a given recipient group.
 * The platform only shortlists; the hospital makes the final medical decision.
 */
public final class BloodCompatibility {

    private static final Map<BloodGroup, Set<BloodGroup>> DONORS_FOR = new EnumMap<>(BloodGroup.class);

    static {
        DONORS_FOR.put(O_NEGATIVE,  EnumSet.of(O_NEGATIVE));
        DONORS_FOR.put(O_POSITIVE,  EnumSet.of(O_POSITIVE, O_NEGATIVE));
        DONORS_FOR.put(A_NEGATIVE,  EnumSet.of(A_NEGATIVE, O_NEGATIVE));
        DONORS_FOR.put(A_POSITIVE,  EnumSet.of(A_POSITIVE, A_NEGATIVE, O_POSITIVE, O_NEGATIVE));
        DONORS_FOR.put(B_NEGATIVE,  EnumSet.of(B_NEGATIVE, O_NEGATIVE));
        DONORS_FOR.put(B_POSITIVE,  EnumSet.of(B_POSITIVE, B_NEGATIVE, O_POSITIVE, O_NEGATIVE));
        DONORS_FOR.put(AB_NEGATIVE, EnumSet.of(AB_NEGATIVE, A_NEGATIVE, B_NEGATIVE, O_NEGATIVE));
        DONORS_FOR.put(AB_POSITIVE, EnumSet.allOf(BloodGroup.class));
    }

    private BloodCompatibility() {
    }

    /** Donor groups that can give to this recipient group (always includes the exact group). */
    public static Set<BloodGroup> compatibleDonorGroups(BloodGroup recipient) {
        return Collections.unmodifiableSet(DONORS_FOR.get(recipient));
    }

    public static boolean canDonate(BloodGroup donor, BloodGroup recipient) {
        return DONORS_FOR.get(recipient).contains(donor);
    }
}