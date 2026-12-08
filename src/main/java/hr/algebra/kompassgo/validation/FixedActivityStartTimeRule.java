package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Activity;

// Mirrors CK_Activity_IsFixed from initDB.sql: a fixed activity must have a start time
public class FixedActivityStartTimeRule implements ValidationRule<Activity> {

    @Override
    public void validate(Activity activity) {
        if (activity.isFixed() && activity.getStartTime() == null) {
            throw new ValidationException("Fiksna aktivnost mora imati vrijeme početka.");
        }
    }
}