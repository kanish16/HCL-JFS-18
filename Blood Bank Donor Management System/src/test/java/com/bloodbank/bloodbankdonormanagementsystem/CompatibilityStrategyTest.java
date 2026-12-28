package com.bloodbank.bloodbankdonormanagementsystem;

import com.bloodbank.bloodbankdonormanagementsystem.strategy.CompatibilityStrategy;
import com.bloodbank.bloodbankdonormanagementsystem.strategy.PlasmaCompatibilityStrategy;
import com.bloodbank.bloodbankdonormanagementsystem.strategy.RedBloodCellCompatibilityStrategy;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompatibilityStrategyTest {

    private final CompatibilityStrategy rbcStrategy = new RedBloodCellCompatibilityStrategy();
    private final CompatibilityStrategy plasmaStrategy = new PlasmaCompatibilityStrategy();

    @Test
    void rbcUniversalRecipientAndONegativeOnly() {
        assertEquals(Set.of("O-"), rbcStrategy.getCompatibleDonorGroups("O-"));
        assertEquals(
                Set.of("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"),
                rbcStrategy.getCompatibleDonorGroups("AB+")
        );
    }

    @Test
    void rbcSpecificRecipientMatchesMatrix() {
        assertEquals(Set.of("O-", "A-"), rbcStrategy.getCompatibleDonorGroups("A-"));
        assertTrue(rbcStrategy.getCompatibleDonorGroups("B+").contains("O-"));
        assertFalse(rbcStrategy.getCompatibleDonorGroups("B+").contains("A+"));
    }

    @Test
    void plasmaUniversalRecipientAndABPositiveOnly() {
        assertEquals(
                Set.of("O-", "O+", "A-", "A+", "B-", "B+", "AB-", "AB+"),
                plasmaStrategy.getCompatibleDonorGroups("O-")
        );
        assertEquals(Set.of("AB+"), plasmaStrategy.getCompatibleDonorGroups("AB+"));
    }

    @Test
    void plasmaSpecificRecipientMatchesMatrix() {
        assertEquals(Set.of("A+", "AB+"), plasmaStrategy.getCompatibleDonorGroups("A+"));
        assertTrue(plasmaStrategy.getCompatibleDonorGroups("AB-").contains("AB+"));
        assertFalse(plasmaStrategy.getCompatibleDonorGroups("AB-").contains("O-"));
    }

    @Test
    void unknownBloodGroupReturnsEmptySet() {
        assertTrue(CompatibilityStrategy.RED_BLOOD_CELL.getCompatibleDonorGroups("INVALID").isEmpty());
        assertTrue(CompatibilityStrategy.PLASMA.getCompatibleDonorGroups("INVALID").isEmpty());
        assertTrue(CompatibilityStrategy.PLATELETS.getCompatibleDonorGroups("INVALID").isEmpty());
    }

    @Test
    void strategyRegistryResolvesComponentTypesCaseInsensitivelyAndDefaultsToRbc() {
        assertEquals(
                CompatibilityStrategy.RED_BLOOD_CELL,
                CompatibilityStrategy.getStrategyForComponent("prbc")
        );
        assertEquals(
                CompatibilityStrategy.RED_BLOOD_CELL,
                CompatibilityStrategy.getStrategyForComponent("WHOLE_BLOOD")
        );
        assertEquals(
                CompatibilityStrategy.PLASMA,
                CompatibilityStrategy.getStrategyForComponent("ffp")
        );
        assertEquals(
                CompatibilityStrategy.PLATELETS,
                CompatibilityStrategy.getStrategyForComponent("PLATELETS")
        );
        assertEquals(
                CompatibilityStrategy.RED_BLOOD_CELL,
                CompatibilityStrategy.getStrategyForComponent(null)
        );
        assertEquals(
                CompatibilityStrategy.RED_BLOOD_CELL,
                CompatibilityStrategy.getStrategyForComponent("UNKNOWN")
        );
    }
}