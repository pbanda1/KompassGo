package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Activity;

public class ActivityDurationRule implements ValidationRule<Activity> {

    // CK_Activity_DurationMin in initDB.sql only requires > 0; a day is the sensible upper bound
    private static final int MAX_MINUTES = 24 * 60;

    @Override
    public void validate(Activity activity) {
        if (activity.getDurationMin() <= 0) {
            throw new ValidationException("Trajanje mora biti veće od nule.");
        }
        if (activity.getDurationMin() > MAX_MINUTES) {
            throw new ValidationException("Trajanje ne može biti dulje od 24 sata.");
        }
    }
}