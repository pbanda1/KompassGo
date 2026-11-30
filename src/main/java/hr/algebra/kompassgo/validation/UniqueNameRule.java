package hr.algebra.kompassgo.validation;

import hr.algebra.kompassgo._interface.ILocationRepository;
import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;

public class UniqueNameRule implements ValidationRule<Location> {

    private final ILocationRepository repository;

    public UniqueNameRule(ILocationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void validate(Location location) {
        if (location.getName() == null) {
            return; // NameRequiredRule reports a missing name
        }
        String name = location.getName().trim();
        boolean taken = repository.findByUserId(location.getUserId()).stream()
                .anyMatch(other -> other.getId() != location.getId()
                        && other.getName().equalsIgnoreCase(name));
        if (taken) {
            throw new ValidationException("Već imaš lokaciju s nazivom \"" + name + "\".");
        }
    }
}