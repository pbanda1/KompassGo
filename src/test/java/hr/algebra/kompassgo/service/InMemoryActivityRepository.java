package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.IActivityRepository;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.model.entity.Activity;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Fake repository for tests: keeps activities in a map instead of the database (LSP)
class InMemoryActivityRepository implements IActivityRepository {

    private final Map<Integer, Activity> activities = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public List<Activity> findAll() {
        return new ArrayList<>(activities.values());
    }

    @Override
    public List<Activity> findByUserId(int userId) {
        return activities.values().stream()
                .filter(activity -> activity.getUserId() == userId)
                .toList();
    }

    @Override
    public Optional<Activity> findById(Integer id) {
        return Optional.ofNullable(activities.get(id));
    }

    @Override
    public void save(Activity activity) {
        activity.setId(nextId++);
        activities.put(activity.getId(), activity);
    }

    @Override
    public void update(Activity activity) {
        if (!activities.containsKey(activity.getId())) {
            throw new RepositoryException("Activity not found, id = " + activity.getId());
        }
        activities.put(activity.getId(), activity);
    }

    @Override
    public void deleteById(Integer id) {
        if (activities.remove(id) == null) {
            throw new RepositoryException("Activity not found, id = " + id);
        }
    }
}