package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;

public class AddressMaxLengthRule implements ValidationRule<Location> {

    private static final int MAX = 200; // Location.Address is VARCHAR(200)

    @Override
    public void validate(Location location) {
        String address = location.getAddress();
        if (address != null && address.length() > MAX) {
            throw new ValidationException("Adresa može imati najviše " + MAX + " znakova.");
        }
    }
}