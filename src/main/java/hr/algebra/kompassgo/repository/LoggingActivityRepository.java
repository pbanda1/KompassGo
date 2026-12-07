package hr.algebra.kompassgo.repository;

import hr.algebra.kompassgo._interface.IActivityRepository;
import hr.algebra.kompassgo.model.entity.Activity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Measures how long every repository call takes (SCRUM-91).
 *
 * <p><b>Decorator pattern (structural).</b> It implements {@link IActivityRepository}
 * and holds another {@link IActivityRepository}, so it can be wrapped around the real
 * repository without either side knowing:
 * {@code new LoggingActivityRepository(new ActivityRepository())}.
 * {@code ActivityService} keeps talking to the interface and cannot tell the difference.
 *
 * <p><b>Why a Decorator and not a Proxy.</b> Both wrap an object and keep its interface,
 * but a Proxy controls <i>whether</i> the call reaches the subject — it can cache, delay
 * or refuse it, like {@code CachingGeoLocatorProxy} does for Nominatim. This class never
 * changes what happens: every call is passed through exactly once and only gets a timing
 * line around it. Adding behaviour on top of an unchanged call is a Decorator.
 *
 * <p>Timing is written to the log, so turning it off means dropping one line in
 * {@code createDefault()} — the repository itself is never touched.
 */
public class LoggingActivityRepository implements IActivityRepository {

    private static final Logger log = LoggerFactory.getLogger(LoggingActivityRepository.class);

    private final IActivityRepository inner;

    public LoggingActivityRepository(IActivityRepository inner) {
        this.inner = inner;
    }

    @Override
    public List<Activity> findAll() {
        return timed("findAll", inner::findAll);
    }

    @Override
    public List<Activity> findByUserId(int userId) {
        return timed("findByUserId(" + userId + ")", () -> inner.findByUserId(userId));
    }

    @Override
    public Optional<Activity> findById(Integer id) {
        return timed("findById(" + id + ")", () -> inner.findById(id));
    }

    @Override
    public void save(Activity activity) {
        timed("save", () -> {
            inner.save(activity);
            return null;
        });
    }

    @Override
    public void update(Activity activity) {
        timed("update(" + activity.getId() + ")", () -> {
            inner.update(activity);
            return null;
        });
    }

    @Override
    public void deleteById(Integer id) {
        timed("deleteById(" + id + ")", () -> {
            inner.deleteById(id);
            return null;
        });
    }

    // Runs the wrapped call and logs how long it took, whether it succeeded or failed
    private <R> R timed(String call, Supplier<R> operation) {
        long start = System.nanoTime();
        try {
            return operation.get();
        } finally {
            log.debug("ActivityRepository.{} took {} ms", call, (System.nanoTime() - start) / 1_000_000);
        }
    }
}