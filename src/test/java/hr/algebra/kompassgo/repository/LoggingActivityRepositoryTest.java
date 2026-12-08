package hr.algebra.kompassgo.repository;

import hr.algebra.kompassgo._interface.IActivityRepository;
import hr.algebra.kompassgo.model.entity.Activity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Proves the decorator behaves like a decorator and not like a proxy:
 * every call reaches the wrapped repository exactly once and comes back unchanged.
 */
class LoggingActivityRepositoryTest {

    /** Counts how often it was called and what it was asked for. */
    private static class CountingRepository implements IActivityRepository {

        private int findAllCalls;
        private int saveCalls;
        private final List<Activity> stored = List.of(
                Activity.builder().forUser(1).named("Ucenje").lasting(60).build());

        @Override
        public List<Activity> findAll() {
            findAllCalls++;
            return stored;
        }

        @Override
        public List<Activity> findByUserId(int userId) {
            return stored;
        }

        @Override
        public Optional<Activity> findById(Integer id) {
            return stored.stream().findFirst();
        }

        @Override
        public void save(Activity activity) {
            saveCalls++;
        }

        @Override
        public void update(Activity activity) {
            throw new IllegalStateException("boom");
        }

        @Override
        public void deleteById(Integer id) {
        }
    }

    @Test
    @DisplayName("The result is passed through untouched")
    void returnsWhatTheWrappedRepositoryReturns() {
        CountingRepository inner = new CountingRepository();

        List<Activity> result = new LoggingActivityRepository(inner).findAll();

        assertSame(inner.findAll(), result);
    }

    @Test
    @DisplayName("Each call reaches the wrapped repository exactly once - nothing is cached")
    void callsThroughEveryTime() {
        CountingRepository inner = new CountingRepository();
        IActivityRepository decorated = new LoggingActivityRepository(inner);

        decorated.findAll();
        decorated.findAll();
        decorated.findAll();

        assertEquals(3, inner.findAllCalls);
    }

    @Test
    @DisplayName("Writing calls through as well")
    void passesWritesThrough() {
        CountingRepository inner = new CountingRepository();

        new LoggingActivityRepository(inner)
                .save(Activity.builder().forUser(1).named("Trening").lasting(45).build());

        assertEquals(1, inner.saveCalls);
    }

    @Test
    @DisplayName("An error from the wrapped repository is not swallowed")
    void letsErrorsThrough() {
        IActivityRepository decorated = new LoggingActivityRepository(new CountingRepository());

        assertThrows(IllegalStateException.class,
                () -> decorated.update(Activity.builder().forUser(1).named("X").lasting(10).build()));
    }
}