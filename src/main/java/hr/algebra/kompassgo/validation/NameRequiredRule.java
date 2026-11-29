package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;

public class NameRequiredRule implements ValidationRule<Location> {

    @Override
    public void validate(Location location) {
        if (location.getName() == null || location.getName().isBlank()) {
            throw new ValidationException("Naziv lokacije je obavezan.");
        }
    }
}