package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Activity;

public class ActivityNameRequiredRule implements ValidationRule<Activity> {

    @Override
    public void validate(Activity activity) {
        if (activity.getName() == null || activity.getName().isBlank()) {
            throw new ValidationException("Naziv aktivnosti je obavezan.");
        }
    }
}