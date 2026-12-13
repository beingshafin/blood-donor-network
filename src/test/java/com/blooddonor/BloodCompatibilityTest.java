package com.blooddonor;

import com.blooddonor.entity.BloodGroup;
import com.blooddonor.util.BloodCompatibility;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** Quick sanity checks for the compatibility table. Run with: mvn test */
class BloodCompatibilityTest {

    @Test void oNegativeCanGiveToEveryone() {
        for (BloodGroup recipient : BloodGroup.values()) {
            assertTrue(BloodCompatibility.canDonate(BloodGroup.O_NEGATIVE, recipient));
        }
    }

    @Test void abPositiveCanReceiveFromEveryone() {
        assertEquals(8, BloodCompatibility.donorGroupsFor(BloodGroup.AB_POSITIVE).size());
    }

    @Test void oNegativeCanReceiveOnlyFromONegative() {
        assertEquals(1, BloodCompatibility.donorGroupsFor(BloodGroup.O_NEGATIVE).size());
        assertFalse(BloodCompatibility.canDonate(BloodGroup.A_POSITIVE, BloodGroup.O_NEGATIVE));
    }
}
