package hr.algebra.kompassgo.strategy;

import hr.algebra.kompassgo._interface.SchedulingPreference;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * "Dopušteni intervali – sustav bira termin" from wireframe M2-04, in the form the
 * database supports today: the generator may place the activity anywhere, as long as
 * it is not after the deadline.
 *
 * <p>The from/to times and chosen weekdays from the wireframe are the next step
 * (`AllowedIntervalsStrategy`) and need three new columns on the Activity table.
 */
public class FlexibleStrategy implements SchedulingPreference {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy.");

    private final LocalDate deadline; // may be null: no deadline at all

    public FlexibleStrategy(LocalDate deadline) {
        this.deadline = deadline;
    }

    @Override
    public String describe() {
        return deadline == null ? "Fleksibilno" : "Fleksibilno, do " + FORMAT.format(deadline);
    }

    @Override
    public boolean canStartAt(LocalDateTime candidate) {
        if (candidate == null) {
            return false;
        }
        return deadline == null || !candidate.toLocalDate().isAfter(deadline);
    }

    public LocalDate getDeadline() {
        return deadline;
    }
}