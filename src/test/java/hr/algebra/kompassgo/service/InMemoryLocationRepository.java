package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.ILocationRepository;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.model.entity.Location;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Fake repository for tests: keeps locations in a map instead of the database (LSP)
class InMemoryLocationRepository implements ILocationRepository {

    private final Map<Integer, Location> locations = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public List<Location> findAll() {
        return new ArrayList<>(locations.values());
    }

    @Override
    public List<Location> findByUserId(int userId) {
        return locations.values().stream()
                .filter(location -> location.getUserId() == userId)
                .toList();
    }

    @Override
    public Optional<Location> findById(Integer id) {
        return Optional.ofNullable(locations.get(id));
    }

    @Override
    public void save(Location location) {
        location.setId(nextId++);
        locations.put(location.getId(), location);
    }

    @Override
    public void update(Location location) {
        if (!locations.containsKey(location.getId())) {
            throw new RepositoryException("Location not found, id = " + location.getId());
        }
        locations.put(location.getId(), location);
    }

    @Override
    public void deleteById(Integer id) {
        if (locations.remove(id) == null) {
            throw new RepositoryException("Location not found, id = " + id);
        }
    }
}