package hr.algebra.kompassgo.strategy;

import hr.algebra.kompassgo._interface.SchedulingPreference;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * "Fiksni termin – točan datum i vrijeme" from wireframe M2-04.
 *
 * <p>The activity happens exactly then; the schedule generator may not move it.
 */
public final class FixedTimeStrategy implements SchedulingPreference {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM. 'u' HH:mm");

    private final LocalDateTime startTime;

    public FixedTimeStrategy(LocalDateTime startTime) {
        if (startTime == null) {
            throw new IllegalArgumentException("a fixed activity needs a start time");
        }
        this.startTime = startTime;
    }

    @Override
    public String describe() {
        return "Fiksno, " + FORMAT.format(startTime);
    }

    @Override
    public boolean canStartAt(LocalDateTime candidate) {
        return startTime.equals(candidate);
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }
}