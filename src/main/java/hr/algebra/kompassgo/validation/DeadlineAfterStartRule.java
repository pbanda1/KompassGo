package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Activity;

// A fixed activity cannot start after its own deadline
public class DeadlineAfterStartRule implements ValidationRule<Activity> {

    @Override
    public void validate(Activity activity) {
        if (activity.getDeadline() == null || activity.getStartTime() == null) {
            return;
        }
        if (activity.getStartTime().toLocalDate().isAfter(activity.getDeadline())) {
            throw new ValidationException("Aktivnost počinje nakon svog roka.");
        }
    }
}