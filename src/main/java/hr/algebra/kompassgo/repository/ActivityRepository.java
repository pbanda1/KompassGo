package hr.algebra.kompassgo.repository;

import hr.algebra.kompassgo._interface.IActivityRepository;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.model.entity.Activity;
import hr.algebra.kompassgo.util.DatabaseUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// Activities in the database (SCRUM-89)
public class ActivityRepository implements IActivityRepository {

    private static final Logger log = LoggerFactory.getLogger(ActivityRepository.class);

    /// STATEMENTS////
    private static final String SELECT_ACTIVITY = """
            SELECT ID, UserID, LocationID, Name, DurationMin, IsFixed, StartTime, Priority, IsOptional, Deadline
            FROM Activity
            """;

    private static final String INSERT_ACTIVITY = """
            INSERT INTO Activity (UserID, LocationID, Name, DurationMin, IsFixed, StartTime, Priority, IsOptional, Deadline)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

    private static final String UPDATE_ACTIVITY = """
            UPDATE Activity
            SET LocationID = ?, Name = ?, DurationMin = ?, IsFixed = ?, StartTime = ?,
                Priority = ?, IsOptional = ?, Deadline = ?
            WHERE ID = ?
            """;

    private static final String DELETE_ACTIVITY = """
            DELETE FROM Activity
            WHERE ID = ?
            """;

    /// FUNCTIONS////
    @Override
    public List<Activity> findAll() {
        return query(SELECT_ACTIVITY + " ORDER BY StartTime, Name", null,
                "Error while fetching activities");
    }

    @Override
    public List<Activity> findByUserId(int userId) {
        return query(SELECT_ACTIVITY + " WHERE UserID = ? ORDER BY StartTime, Name", userId,
                "Error while fetching activities for user");
    }

    @Override
    public Optional<Activity> findById(Integer id) {
        return query(SELECT_ACTIVITY + " WHERE ID = ?", id, "Error while finding activity by id")
                .stream().findFirst();
    }

    @Override
    public void save(Activity activity) {
        try (PreparedStatement ps = DatabaseUtility.getConnection()
                .prepareStatement(INSERT_ACTIVITY, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, activity.getUserId());
            setNullableInt(ps, 2, activity.getLocationId());
            ps.setString(3, activity.getName());
            ps.setInt(4, activity.getDurationMin());
            ps.setBoolean(5, activity.isFixed());
            setNullableTimestamp(ps, 6, activity.getStartTime());
            ps.setString(7, activity.getPriority().name());
            ps.setBoolean(8, activity.isOptional());
            setNullableDate(ps, 9, activity.getDeadline());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    activity.setId(keys.getInt(1));
                }
            }
            log.info("Activity saved: {}", activity.getName());
        } catch (SQLException e) {
            String msg = "Error while saving activity";
            log.error(msg, e);
            throw new RepositoryException(msg, e);
        }
    }

    @Override
    public void update(Activity activity) {
        try (PreparedStatement ps = DatabaseUtility.getConnection().prepareStatement(UPDATE_ACTIVITY)) {
            setNullableInt(ps, 1, activity.getLocationId());
            ps.setString(2, activity.getName());
            ps.setInt(3, activity.getDurationMin());
            ps.setBoolean(4, activity.isFixed());
            setNullableTimestamp(ps, 5, activity.getStartTime());
            ps.setString(6, activity.getPriority().name());
            ps.setBoolean(7, activity.isOptional());
            setNullableDate(ps, 8, activity.getDeadline());
            ps.setInt(9, activity.getId());

            if (ps.executeUpdate() == 0) {
                throw new RepositoryException("Activity not found, id = " + activity.getId());
            }
            log.info("Activity updated: id = {}", activity.getId());
        } catch (SQLException e) {
            String msg = "Error while updating activity";
            log.error(msg, e);
            throw new RepositoryException(msg, e);
        }
    }

    @Override
    public void deleteById(Integer id) {
        try (PreparedStatement ps = DatabaseUtility.getConnection().prepareStatement(DELETE_ACTIVITY)) {
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new RepositoryException("Activity not found, id = " + id);
            }
            log.info("Activity deleted: id = {}", id);
        } catch (SQLException e) {
            String msg = "Error while deleting activity";
            log.error(msg, e);
            throw new RepositoryException(msg, e);
        }
    }

    // SELECT with zero or one int parameter -> list of activities
    private List<Activity> query(String sql, Integer param, String errorMsg) {
        List<Activity> activities = new ArrayList<>();
        try (PreparedStatement ps = DatabaseUtility.getConnection().prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    activities.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            log.error(errorMsg, e);
            throw new RepositoryException(errorMsg, e);
        }
        return activities;
    }

    // FROM DB TO JAVA OBJECT: one row of Activity -> one Activity
    private Activity mapRow(ResultSet rs) throws SQLException {
        int rawLocationId = rs.getInt("LocationID");
        Integer locationId = rs.wasNull() ? null : rawLocationId; // wasNull() refers to the column just read
        Timestamp startTime = rs.getTimestamp("StartTime");
        Date deadline = rs.getDate("Deadline");

        return new Activity(
                rs.getInt("ID"),
                rs.getInt("UserID"),
                locationId,
                rs.getString("Name"),
                rs.getInt("DurationMin"),
                rs.getBoolean("IsFixed"),
                startTime == null ? null : startTime.toLocalDateTime(),
                rs.getString("Priority"),
                rs.getBoolean("IsOptional"),
                deadline == null ? null : deadline.toLocalDate()
        );
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
        }
    }

    private void setNullableTimestamp(PreparedStatement ps, int index, java.time.LocalDateTime value)
            throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(index, Timestamp.valueOf(value));
        }
    }

    private void setNullableDate(PreparedStatement ps, int index, java.time.LocalDate value)
            throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value));
        }
    }
}