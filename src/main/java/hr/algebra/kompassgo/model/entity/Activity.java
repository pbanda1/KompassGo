package hr.algebra.kompassgo.model.entity;

import hr.algebra.kompassgo.model.enums.Priority;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * One activity in the user's week (SCRUM-89).
 *
 * <p><b>Builder pattern (creational).</b> An activity has nine fields and three of them
 * are optional (location, start time, deadline), so the old call looked like
 * {@code new Activity(0, 2, null, "Ucenje", 120, false, null, "HIGH", false, null)} —
 * a row of nulls nobody can read. {@link Builder} names every step and
 * {@link Builder#build()} refuses to create an activity that the database would
 * reject anyway: a fixed activity without a start time breaks the CK_Activity_IsFixed
 * constraint in initDB.sql.
 *
 * <p>The long constructor below stays, but only the repository uses it when it turns
 * a database row back into an object.
 */
public class Activity extends BaseEntity {

    private int userId;
    private Integer locationId;      // may be null (activity without a location)
    private String name;
    private int durationMin;
    private boolean fixed;
    private LocalDateTime startTime; // required only for a fixed activity
    private Priority priority;
    private boolean optional;
    private LocalDate deadline;      // may be null

    public Activity() {
        this.priority = Priority.MEDIUM;
    }

    // READ FROM DB: priority is stored as text
    public Activity(int id, int userId, Integer locationId, String name, int durationMin, boolean fixed,
                    LocalDateTime startTime, String priority, boolean optional, LocalDate deadline) {
        this.id = id;
        this.userId = userId;
        this.locationId = locationId;
        this.name = name;
        this.durationMin = durationMin;
        this.fixed = fixed;
        this.startTime = startTime;
        this.priority = Priority.valueOf(priority);
        this.optional = optional;
        this.deadline = deadline;
    }

    private Activity(Builder builder) {
        this.id = builder.id;
        this.userId = builder.userId;
        this.locationId = builder.locationId;
        this.name = builder.name;
        this.durationMin = builder.durationMin;
        this.fixed = builder.startTime != null;
        this.startTime = builder.startTime;
        this.priority = builder.priority;
        this.optional = builder.optional;
        this.deadline = builder.deadline;
    }

    /** Entry point of the Builder: {@code Activity.builder().forUser(2)...build()} */
    public static Builder builder() {
        return new Builder();
    }

    /** End time of a fixed activity, null for a flexible one. */
    public LocalDateTime getEndTime() {
        return startTime == null ? null : startTime.plusMinutes(durationMin);
    }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public Integer getLocationId() { return locationId; }
    public void setLocationId(Integer locationId) { this.locationId = locationId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getDurationMin() { return durationMin; }
    public void setDurationMin(int durationMin) { this.durationMin = durationMin; }

    public boolean isFixed() { return fixed; }
    public void setFixed(boolean fixed) { this.fixed = fixed; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public Priority getPriority() { return priority; }
    public void setPriority(Priority priority) { this.priority = priority; }

    public boolean isOptional() { return optional; }
    public void setOptional(boolean optional) { this.optional = optional; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Activity other)) return false;
        return id == other.id && userId == other.userId && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, userId, name);
    }

    @Override
    public String toString() {
        return "Activity{id=" + id + ", name='" + name + "', durationMin=" + durationMin
                + ", fixed=" + fixed + ", startTime=" + startTime + ", priority=" + priority.name() + "}";
    }

    /**
     * Builds an activity step by step. Only the user, the name and the duration are
     * required; everything else has a sensible default.
     */
    public static final class Builder {

        private int id;                             // 0 = not saved yet
        private int userId;
        private Integer locationId;
        private String name;
        private int durationMin;
        private LocalDateTime startTime;            // set => the activity is fixed
        private Priority priority = Priority.MEDIUM;
        private boolean optional;
        private LocalDate deadline;

        private Builder() {
        }

        /** Used when editing: keeps the database id of an existing activity. */
        public Builder withId(int id) {
            this.id = id;
            return this;
        }

        public Builder forUser(int userId) {
            this.userId = userId;
            return this;
        }

        public Builder named(String name) {
            this.name = name == null || name.isBlank() ? null : name.trim();
            return this;
        }

        public Builder lasting(int durationMin) {
            this.durationMin = durationMin;
            return this;
        }

        public Builder at(Integer locationId) {
            this.locationId = locationId;
            return this;
        }

        /** Makes the activity fixed: it happens at this exact time. */
        public Builder startingAt(LocalDateTime startTime) {
            this.startTime = startTime;
            return this;
        }

        public Builder withPriority(Priority priority) {
            this.priority = priority == null ? Priority.MEDIUM : priority;
            return this;
        }

        public Builder optional(boolean optional) {
            this.optional = optional;
            return this;
        }

        public Builder until(LocalDate deadline) {
            this.deadline = deadline;
            return this;
        }

        /**
         * Creates the activity, or throws when the required parts are missing.
         * These are the same rules the database enforces, checked before the trip to the database.
         */
        public Activity build() {
            if (userId <= 0) {
                throw new IllegalStateException("Activity needs a user");
            }
            if (name == null) {
                throw new IllegalStateException("Activity needs a name");
            }
            if (durationMin <= 0) {
                throw new IllegalStateException("Activity duration must be greater than zero");
            }
            return new Activity(this);
        }
    }
}