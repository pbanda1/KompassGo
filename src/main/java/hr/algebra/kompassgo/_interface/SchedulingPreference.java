package hr.algebra.kompassgo._interface;

import hr.algebra.kompassgo.model.entity.Activity;
import hr.algebra.kompassgo.strategy.FixedTimeStrategy;
import hr.algebra.kompassgo.strategy.FlexibleStrategy;

import java.time.LocalDateTime;

/**
 * When an activity is allowed to happen (SCRUM-101).
 *
 * <p><b>Strategy pattern (behavioral).</b> Wireframe M2-04 "Kada se aktivnost smije izvršiti"
 * offers a choice: a fixed appointment at an exact date and time, or a flexible activity the
 * schedule generator may place itself. Each choice is its own class behind this interface,
 * so nothing has to ask which kind of activity it is holding.
 *
 * <p>{@link #describe()} is what the "Termin" column on M2-01 shows, and
 * {@link #canStartAt(LocalDateTime)} is what the schedule generator (E3) will ask before
 * putting an activity into a slot.
 *
 * <p>The wireframe's third option — allowed intervals with from/to times and chosen weekdays —
 * is the next implementation. It needs three new columns on the Activity table, so it is left
 * for M2-04. When it arrives, it is one new class: neither the service nor the screen changes.
 */
public interface SchedulingPreference {

    /** Short text for the user, e.g. "Fiksno, 08.12. u 08:00". */
    String describe();

    /** Whether the activity may start at this moment. */
    boolean canStartAt(LocalDateTime candidate);

    /**
     * Picks the right strategy for an activity that came out of the database.
     * This is the single place where stored columns become a strategy object.
     */
    static SchedulingPreference of(Activity activity) {
        return activity.isFixed() && activity.getStartTime() != null
                ? new FixedTimeStrategy(activity.getStartTime())
                : new FlexibleStrategy(activity.getDeadline());
    }
}