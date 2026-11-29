package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.ILocationRepository;
import hr.algebra.kompassgo._interface.ValidationRule;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.repository.LocationRepository;
import hr.algebra.kompassgo.validation.AddressMaxLengthRule;
import hr.algebra.kompassgo.validation.NameMaxLengthRule;
import hr.algebra.kompassgo.validation.NameRequiredRule;
import hr.algebra.kompassgo.validation.UniqueNameRule;

import java.util.List;

public class LocationService {

    private final ILocationRepository repository;
    private final List<ValidationRule<Location>> rules;

    // Dependencies come from outside (DIP): tests can pass a fake repository
    public LocationService(ILocationRepository repository, List<ValidationRule<Location>> rules) {
        this.repository = repository;
        this.rules = List.copyOf(rules);
    }

    // Real wiring used by the app: database repository + all location rules
    public static LocationService createDefault() {
        ILocationRepository repository = new LocationRepository();
        return new LocationService(repository, List.of(
                new NameRequiredRule(),
                new NameMaxLengthRule(),
                new AddressMaxLengthRule(),
                new UniqueNameRule(repository)
        ));
    }

    public List<Location> getLocationsForUser(int userId) {
        return repository.findByUserId(userId);
    }

    public Location addLocation(int userId, String name, String address) {
        Location location = new Location(userId, clean(name), clean(address));
        validate(location);
        repository.save(location);
        return location;
    }

    public void updateLocation(Location location) {
        location.setName(clean(location.getName()));
        location.setAddress(clean(location.getAddress()));
        validate(location);
        repository.update(location);
    }

    public void deleteLocation(int id) {
        repository.deleteById(id);
    }

    // Runs every rule; the first broken rule throws ValidationException
    private void validate(Location location) {
        rules.forEach(rule -> rule.validate(location));
    }

    // Trims text; empty text becomes null
    private String clean(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return text.trim();
    }
}