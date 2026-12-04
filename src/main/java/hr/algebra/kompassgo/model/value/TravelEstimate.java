package hr.algebra.kompassgo.model.value;

import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.model.enums.TravelMode;

import java.time.LocalDateTime;

// Result of a travel time estimate, built step by step (SCRUM-82, Builder pattern)
public final class TravelEstimate {

    private final Location from;
    private final Location to;
    private final TravelMode mode;
    private final double distanceKm;
    private final int minutes;
    private final LocalDateTime departure; // optional

    private TravelEstimate(Builder builder) {
        this.from = builder.from;
        this.to = builder.to;
        this.mode = builder.mode;
        this.distanceKm = builder.distanceKm;
        this.minutes = builder.minutes;
        this.departure = builder.departure;
    }

    public static Builder builder() {
        return new Builder();
    }

    public Location getFrom() { return from; }
    public Location getTo() { return to; }
    public TravelMode getMode() { return mode; }
    public double getDistanceKm() { return distanceKm; }
    public int getMinutes() { return minutes; }
    public LocalDateTime getDeparture() { return departure; }

    // Arrival time, or null when no departure time was given
    public LocalDateTime getArrival() {
        return departure == null ? null : departure.plusMinutes(minutes);
    }

    @Override
    public String toString() {
        return "%s -> %s: %.1f km, %d min (%s)".formatted(
                from.getName(), to.getName(), distanceKm, minutes, mode);
    }

    public static final class Builder {

        private Location from;
        private Location to;
        private TravelMode mode;
        private double distanceKm = -1; // -1 = not set
        private int minutes = -1;
        private LocalDateTime departure;

        private Builder() {
        }

        public Builder from(Location from) {
            this.from = from;
            return this;
        }

        public Builder to(Location to) {
            this.to = to;
            return this;
        }

        public Builder mode(TravelMode mode) {
            this.mode = mode;
            return this;
        }

        public Builder distanceKm(double distanceKm) {
            this.distanceKm = distanceKm;
            return this;
        }

        public Builder minutes(int minutes) {
            this.minutes = minutes;
            return this;
        }

        public Builder departure(LocalDateTime departure) {
            this.departure = departure;
            return this;
        }

        // Checks that everything required is set before creating the estimate
        public TravelEstimate build() {
            if (from == null || to == null) {
                throw new IllegalStateException("Start and end location are required.");
            }
            if (mode == null) {
                throw new IllegalStateException("Travel mode is required.");
            }
            if (distanceKm < 0) {
                throw new IllegalStateException("Distance must be set and not negative.");
            }
            if (minutes < 0) {
                throw new IllegalStateException("Minutes must be set and not negative.");
            }
            return new TravelEstimate(this);
        }
    }
}