package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Activity;

public class ActivityNameMaxLengthRule implements ValidationRule<Activity> {

    // Activity.Name is VARCHAR(150) in initDB.sql
    private static final int MAX_LENGTH = 150;

    @Override
    public void validate(Activity activity) {
        if (activity.getName() != null && activity.getName().length() > MAX_LENGTH) {
            throw new ValidationException("Naziv aktivnosti smije imati najviše " + MAX_LENGTH + " znakova.");
        }
    }
}