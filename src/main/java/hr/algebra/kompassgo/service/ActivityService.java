package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.IActivityRepository;
import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.model.entity.Activity;
import hr.algebra.kompassgo.repository.ActivityRepository;
import hr.algebra.kompassgo.repository.LoggingActivityRepository;
import hr.algebra.kompassgo.validation.ActivityDurationRule;
import hr.algebra.kompassgo.validation.ActivityNameMaxLengthRule;
import hr.algebra.kompassgo.validation.ActivityNameRequiredRule;
import hr.algebra.kompassgo.validation.DeadlineAfterStartRule;
import hr.algebra.kompassgo.validation.FixedActivityStartTimeRule;

import java.util.List;

/**
 * Business logic for activities (SCRUM-100).
 *
 * <p>The repository and the validation rules come in through the constructor. Nothing is
 * looked up statically, so a test can hand the service a repository that keeps activities
 * in a map and the service cannot tell the difference.
 *
 * <p>{@link #createDefault()} is the one place where the real parts are put together.
 */
public final class ActivityService {

    private final IActivityRepository repository;
    private final List<ValidationRule<Activity>> rules;

    public ActivityService(IActivityRepository repository, List<ValidationRule<Activity>> rules) {
        if (repository == null) {
            throw new IllegalArgumentException("repository must not be null");
        }
        this.repository = repository;
        this.rules = List.copyOf(rules);
    }

    /** The wiring the application uses: real repository behind the timing decorator. */
    public static ActivityService createDefault() {
        IActivityRepository repository = new LoggingActivityRepository(new ActivityRepository());

        return new ActivityService(repository, List.of(
                new ActivityNameRequiredRule(),
                new ActivityNameMaxLengthRule(),
                new ActivityDurationRule(),
                new FixedActivityStartTimeRule(),
                new DeadlineAfterStartRule()));
    }

    /** The user's activities, fixed ones first by start time (see the SQL ORDER BY). */
    public List<Activity> getActivitiesForUser(int userId) {
        return repository.findByUserId(userId);
    }

    /** Saves an activity that the Builder has already put together. */
    public Activity add(Activity activity) {
        validate(activity);
        repository.save(activity);
        return activity;
    }

    public void update(Activity activity) {
        validate(activity);
        repository.update(activity);
    }

    public void delete(int id) {
        repository.deleteById(id);
    }

    // Every rule runs; the first broken one throws ValidationException
    private void validate(Activity activity) {
        rules.forEach(rule -> rule.validate(activity));
    }
}