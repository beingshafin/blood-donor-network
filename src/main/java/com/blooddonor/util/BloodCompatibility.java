package com.blooddonor.util;

import com.blooddonor.entity.BloodGroup;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import static com.blooddonor.entity.BloodGroup.*;

/**
 * Full ABO/Rh compatibility table.
 * Rule of thumb: O- can give to everyone, AB+ can receive from everyone.
 */
public final class BloodCompatibility {

    private static final Map<BloodGroup, Set<BloodGroup>> DONORS_FOR = new EnumMap<>(BloodGroup.class);
    static {
        DONORS_FOR.put(O_NEGATIVE,  EnumSet.of(O_NEGATIVE));
        DONORS_FOR.put(O_POSITIVE,  EnumSet.of(O_NEGATIVE, O_POSITIVE));
        DONORS_FOR.put(A_NEGATIVE,  EnumSet.of(O_NEGATIVE, A_NEGATIVE));
        DONORS_FOR.put(A_POSITIVE,  EnumSet.of(O_NEGATIVE, O_POSITIVE, A_NEGATIVE, A_POSITIVE));
        DONORS_FOR.put(B_NEGATIVE,  EnumSet.of(O_NEGATIVE, B_NEGATIVE));
        DONORS_FOR.put(B_POSITIVE,  EnumSet.of(O_NEGATIVE, O_POSITIVE, B_NEGATIVE, B_POSITIVE));
        DONORS_FOR.put(AB_NEGATIVE, EnumSet.of(O_NEGATIVE, A_NEGATIVE, B_NEGATIVE, AB_NEGATIVE));
        DONORS_FOR.put(AB_POSITIVE, EnumSet.allOf(BloodGroup.class));
    }

    private BloodCompatibility() { } // utility class: no instances

    /** Which donor groups can give blood to this recipient group. */
    public static Set<BloodGroup> donorGroupsFor(BloodGroup recipient) {
        return DONORS_FOR.get(recipient);
    }

    /** Can this donor group give to this recipient group? */
    public static boolean canDonate(BloodGroup donor, BloodGroup recipient) {
        return donorGroupsFor(recipient).contains(donor);
    }
}
