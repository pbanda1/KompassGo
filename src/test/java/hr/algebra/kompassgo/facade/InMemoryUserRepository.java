package hr.algebra.kompassgo.facade;

import hr.algebra.kompassgo._interface.IUserRepository;
import hr.algebra.kompassgo.model.entity.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// Fake repository for tests: keeps users in a map instead of the database
class InMemoryUserRepository implements IUserRepository {

    private final Map<String, User> users = new LinkedHashMap<>();
    private int nextId = 1;

    @Override
    public boolean existsByEmail(String email) {
        return email != null && users.containsKey(email.toLowerCase());
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return email == null ? Optional.empty() : Optional.ofNullable(users.get(email.toLowerCase()));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(users.values());
    }

    @Override
    public Optional<User> findById(Integer id) {
        return users.values().stream().filter(user -> user.getId() == id).findFirst();
    }

    @Override
    public void save(User user) {
        user.setId(nextId++);
        users.put(user.getEmail(), user);
    }

    @Override
    public void update(User user) {
        users.put(user.getEmail(), user);
    }

    @Override
    public void deleteById(Integer id) {
        users.values().removeIf(user -> user.getId() == id);
    }
}