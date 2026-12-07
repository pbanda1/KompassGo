package hr.algebra.kompassgo.strategy;

import hr.algebra.kompassgo._interface.SchedulingPreference;
import hr.algebra.kompassgo.model.entity.Activity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SchedulingPreferenceTest {

    private static final LocalDateTime MONDAY_08 = LocalDateTime.of(2026, 12, 7, 8, 0);

    @Test
    @DisplayName("A fixed activity may only start at its own time")
    void fixedAllowsOnlyItsOwnTime() {
        SchedulingPreference fixed = new FixedTimeStrategy(MONDAY_08);

        assertTrue(fixed.canStartAt(MONDAY_08));
        assertFalse(fixed.canStartAt(MONDAY_08.plusHours(1)));
    }

    @Test
    @DisplayName("A fixed activity describes itself with date and time")
    void fixedDescribesDateAndTime() {
        assertEquals("Fiksno, 07.12. u 08:00", new FixedTimeStrategy(MONDAY_08).describe());
    }

    @Test
    @DisplayName("A fixed activity cannot exist without a time")
    void fixedNeedsATime() {
        assertThrows(IllegalArgumentException.class, () -> new FixedTimeStrategy(null));
    }

    @Test
    @DisplayName("A flexible activity without a deadline may start whenever")
    void flexibleWithoutDeadlineAllowsAnything() {
        SchedulingPreference flexible = new FlexibleStrategy(null);

        assertTrue(flexible.canStartAt(MONDAY_08));
        assertTrue(flexible.canStartAt(MONDAY_08.plusYears(1)));
        assertEquals("Fleksibilno", flexible.describe());
    }

    @Test
    @DisplayName("A flexible activity may not start after its deadline")
    void flexibleRespectsDeadline() {
        SchedulingPreference flexible = new FlexibleStrategy(LocalDate.of(2026, 12, 10));

        assertTrue(flexible.canStartAt(LocalDateTime.of(2026, 12, 9, 20, 0)));
        assertTrue(flexible.canStartAt(LocalDateTime.of(2026, 12, 10, 23, 0)));
        assertFalse(flexible.canStartAt(LocalDateTime.of(2026, 12, 11, 7, 0)));
    }

    @Test
    @DisplayName("A flexible activity with a deadline says so")
    void flexibleDescribesDeadline() {
        assertEquals("Fleksibilno, do 10.12.2026.",
                new FlexibleStrategy(LocalDate.of(2026, 12, 10)).describe());
    }

    @Test
    @DisplayName("An activity with a start time gets the fixed strategy")
    void picksFixedForAnActivityWithATime() {
        Activity activity = Activity.builder().forUser(1).named("Predavanje").lasting(90)
                .startingAt(MONDAY_08).build();

        SchedulingPreference preference = SchedulingPreference.of(activity);

        assertInstanceOf(FixedTimeStrategy.class, preference);
        assertEquals("Fiksno, 07.12. u 08:00", preference.describe());
    }

    @Test
    @DisplayName("An activity without a start time gets the flexible strategy, deadline included")
    void picksFlexibleForAnActivityWithoutATime() {
        Activity activity = Activity.builder().forUser(1).named("Ucenje").lasting(120)
                .until(LocalDate.of(2026, 12, 10)).build();

        SchedulingPreference preference = SchedulingPreference.of(activity);

        assertInstanceOf(FlexibleStrategy.class, preference);
        assertFalse(preference.canStartAt(LocalDateTime.of(2026, 12, 11, 9, 0)));
    }
}