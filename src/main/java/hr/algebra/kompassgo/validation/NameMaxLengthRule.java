package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;

public class NameMaxLengthRule implements ValidationRule<Location> {

    private static final int MAX = 100; // Location.Name is VARCHAR(100)

    @Override
    public void validate(Location location) {
        String name = location.getName();
        if (name != null && name.trim().length() > MAX) {
            throw new ValidationException("Naziv može imati najviše " + MAX + " znakova.");
        }
    }
}