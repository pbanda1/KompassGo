package hr.algebra.kompassgo.model.entity;

import hr.algebra.kompassgo.model.enums.Priority;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivityBuilderTest {

    @Test
    @DisplayName("Builder fills in the named steps and leaves the rest at defaults")
    void buildsActivityFromNamedSteps() {
        Activity activity = Activity.builder()
                .forUser(2)
                .named("Ucenje za kolokvij")
                .lasting(120)
                .withPriority(Priority.HIGH)
                .until(LocalDate.of(2026, 12, 20))
                .build();

        assertEquals(2, activity.getUserId());
        assertEquals("Ucenje za kolokvij", activity.getName());
        assertEquals(120, activity.getDurationMin());
        assertEquals(Priority.HIGH, activity.getPriority());
        assertEquals(LocalDate.of(2026, 12, 20), activity.getDeadline());
        assertNull(activity.getLocationId());
        assertFalse(activity.isOptional());
    }

    @Test
    @DisplayName("Priority is MEDIUM when nobody sets it")
    void defaultsToMediumPriority() {
        Activity activity = Activity.builder().forUser(1).named("Trening").lasting(60).build();

        assertEquals(Priority.MEDIUM, activity.getPriority());
    }

    @Test
    @DisplayName("Setting a start time makes the activity fixed")
    void startTimeMakesActivityFixed() {
        LocalDateTime start = LocalDateTime.of(2026, 12, 10, 9, 0);

        Activity fixed = Activity.builder().forUser(1).named("Predavanje").lasting(90)
                .startingAt(start).build();
        Activity flexible = Activity.builder().forUser(1).named("Ucenje").lasting(90).build();

        assertTrue(fixed.isFixed());
        assertEquals(start, fixed.getStartTime());
        assertFalse(flexible.isFixed());
        assertNull(flexible.getStartTime());
    }

    @Test
    @DisplayName("End time is start plus duration, and null for a flexible activity")
    void calculatesEndTime() {
        Activity fixed = Activity.builder().forUser(1).named("Predavanje").lasting(90)
                .startingAt(LocalDateTime.of(2026, 12, 10, 9, 0)).build();

        assertEquals(LocalDateTime.of(2026, 12, 10, 10, 30), fixed.getEndTime());
        assertNull(Activity.builder().forUser(1).named("Ucenje").lasting(90).build().getEndTime());
    }

    @Test
    @DisplayName("build() refuses an activity without a name")
    void rejectsMissingName() {
        Activity.Builder builder = Activity.builder().forUser(1).lasting(60);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("build() refuses a blank name")
    void rejectsBlankName() {
        Activity.Builder builder = Activity.builder().forUser(1).named("   ").lasting(60);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("build() refuses a duration of zero or less")
    void rejectsNonPositiveDuration() {
        Activity.Builder builder = Activity.builder().forUser(1).named("Ucenje").lasting(0);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("build() refuses an activity with no user")
    void rejectsMissingUser() {
        Activity.Builder builder = Activity.builder().named("Ucenje").lasting(60);

        assertThrows(IllegalStateException.class, builder::build);
    }

    @Test
    @DisplayName("The name is trimmed")
    void trimsName() {
        Activity activity = Activity.builder().forUser(1).named("  Trening  ").lasting(60).build();

        assertEquals("Trening", activity.getName());
    }
}