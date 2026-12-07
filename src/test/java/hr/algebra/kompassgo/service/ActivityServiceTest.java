package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Activity;
import hr.algebra.kompassgo.validation.ActivityDurationRule;
import hr.algebra.kompassgo.validation.ActivityNameMaxLengthRule;
import hr.algebra.kompassgo.validation.ActivityNameRequiredRule;
import hr.algebra.kompassgo.validation.DeadlineAfterStartRule;
import hr.algebra.kompassgo.validation.FixedActivityStartTimeRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The service is tested against an in-memory repository, so no database is needed.
 * That is only possible because the repository comes in through the constructor.
 */
class ActivityServiceTest {

    private static final List<ValidationRule<Activity>> RULES = List.of(
            new ActivityNameRequiredRule(),
            new ActivityNameMaxLengthRule(),
            new ActivityDurationRule(),
            new FixedActivityStartTimeRule(),
            new DeadlineAfterStartRule());

    private InMemoryActivityRepository repository;
    private ActivityService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryActivityRepository();
        service = new ActivityService(repository, RULES);
    }

    @Test
    @DisplayName("A valid activity is saved and gets an id")
    void savesValidActivity() {
        Activity activity = service.add(
                Activity.builder().forUser(2).named("Ucenje").lasting(120).build());

        assertTrue(activity.getId() > 0);
        assertEquals(1, repository.findByUserId(2).size());
    }

    @Test
    @DisplayName("An activity longer than a day is refused")
    void rejectsTooLongActivity() {
        Activity activity = Activity.builder().forUser(2).named("Maraton").lasting(2000).build();

        ValidationException e = assertThrows(ValidationException.class, () -> service.add(activity));

        assertTrue(e.getMessage().contains("24"));
    }

    @Test
    @DisplayName("An activity that starts after its own deadline is refused")
    void rejectsStartAfterDeadline() {
        Activity activity = Activity.builder().forUser(2).named("Projekt").lasting(60)
                .startingAt(LocalDateTime.of(2026, 12, 20, 10, 0))
                .until(LocalDate.of(2026, 12, 15))
                .build();

        assertThrows(ValidationException.class, () -> service.add(activity));
    }

    @Test
    @DisplayName("A name longer than 150 characters is refused")
    void rejectsTooLongName() {
        Activity activity = Activity.builder().forUser(2).named("x".repeat(151)).lasting(60).build();

        assertThrows(ValidationException.class, () -> service.add(activity));
    }

    @Test
    @DisplayName("A refused activity is not written to the repository")
    void doesNotSaveRefusedActivity() {
        Activity activity = Activity.builder().forUser(2).named("Maraton").lasting(2000).build();

        assertThrows(ValidationException.class, () -> service.add(activity));
        assertTrue(repository.findByUserId(2).isEmpty());
    }

    @Test
    @DisplayName("Only the activities of the given user come back")
    void returnsOnlyOwnActivities() {
        service.add(Activity.builder().forUser(2).named("Moja").lasting(60).build());
        service.add(Activity.builder().forUser(3).named("Tudja").lasting(60).build());

        List<Activity> mine = service.getActivitiesForUser(2);

        assertEquals(1, mine.size());
        assertEquals("Moja", mine.get(0).getName());
    }

    @Test
    @DisplayName("A service without a repository cannot be created")
    void refusesNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> new ActivityService(null, RULES));
    }

    @Test
    @DisplayName("Updating a saved activity keeps it in the repository")
    void updatesActivity() {
        Activity activity = service.add(
                Activity.builder().forUser(2).named("Ucenje").lasting(60).build());

        activity.setName("Ucenje za kolokvij");
        service.update(activity);

        assertEquals("Ucenje za kolokvij", repository.findByUserId(2).get(0).getName());
    }

    @Test
    @DisplayName("Deleting removes the activity")
    void deletesActivity() {
        Activity activity = service.add(
                Activity.builder().forUser(2).named("Ucenje").lasting(60).build());

        service.delete(activity.getId());

        assertTrue(repository.findByUserId(2).isEmpty());
    }
}