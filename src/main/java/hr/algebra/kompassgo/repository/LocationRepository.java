package hr.algebra.kompassgo.repository;

import hr.algebra.kompassgo._interface.ILocationRepository;
import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.util.DatabaseUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LocationRepository implements ILocationRepository {

    private static final Logger log = LoggerFactory.getLogger(LocationRepository.class);

    /// STATEMENTS////
    private static final String SELECT_LOCATION = """
            SELECT ID, UserID, Name, Address
            FROM Location
            """;

    private static final String INSERT_LOCATION = """
            INSERT INTO Location (UserID, Name, Address)
            VALUES (?, ?, ?)
            """;

    private static final String UPDATE_LOCATION = """
            UPDATE Location
            SET Name = ?, Address = ?
            WHERE ID = ?
            """;

    private static final String DELETE_LOCATION = """
            DELETE FROM Location
            WHERE ID = ?
            """;

    /// FUNCTIONS////
    @Override
    public List<Location> findAll() {
        return query(SELECT_LOCATION + " ORDER BY Name", null, "Error while fetching locations");
    }

    @Override
    public List<Location> findByUserId(int userId) {
        return query(SELECT_LOCATION + " WHERE UserID = ? ORDER BY Name", userId,
                "Error while fetching locations for user");
    }

    @Override
    public Optional<Location> findById(Integer id) {
        return query(SELECT_LOCATION + " WHERE ID = ?", id, "Error while finding location by id")
                .stream().findFirst();
    }

    @Override
    public void save(Location location) {
        try (PreparedStatement ps = DatabaseUtility.getConnection()
                .prepareStatement(INSERT_LOCATION, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, location.getUserId());
            ps.setString(2, location.getName().trim());
            ps.setString(3, location.getAddress());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    location.setId(keys.getInt(1));
                }
            }
            log.info("Location saved: {}", location.getName());
        } catch (SQLException e) {
            String msg = "Error while saving location";
            log.error(msg, e);
            throw new RepositoryException(msg, e);
        }
    }

    @Override
    public void update(Location location) {
        try (PreparedStatement ps = DatabaseUtility.getConnection().prepareStatement(UPDATE_LOCATION)) {
            ps.setString(1, location.getName().trim());
            ps.setString(2, location.getAddress());
            ps.setInt(3, location.getId());

            if (ps.executeUpdate() == 0) {
                throw new RepositoryException("Location not found, id = " + location.getId());
            }
            log.info("Location updated: id = {}", location.getId());
        } catch (SQLException e) {
            String msg = "Error while updating location";
            log.error(msg, e);
            throw new RepositoryException(msg, e);
        }
    }

    @Override
    public void deleteById(Integer id) {
        try (PreparedStatement ps = DatabaseUtility.getConnection().prepareStatement(DELETE_LOCATION)) {
            ps.setInt(1, id);

            if (ps.executeUpdate() == 0) {
                throw new RepositoryException("Location not found, id = " + id);
            }
            log.info("Location deleted: id = {}", id);
        } catch (SQLException e) {
            String msg = "Error while deleting location";
            log.error(msg, e);
            throw new RepositoryException(msg, e);
        }
    }

    // SELECT with zero or one int parameter -> list of locations
    private List<Location> query(String sql, Integer param, String errorMsg) {
        List<Location> locations = new ArrayList<>();
        try (PreparedStatement ps = DatabaseUtility.getConnection().prepareStatement(sql)) {
            if (param != null) {
                ps.setInt(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    locations.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            log.error(errorMsg, e);
            throw new RepositoryException(errorMsg, e);
        }
        return locations;
    }

    // FROM DB TO JAVA OBJECT: one row of Location -> one Location
    private Location mapRow(ResultSet rs) throws SQLException {
        return new Location(
                rs.getInt("ID"),
                rs.getInt("UserID"),
                rs.getString("Name"),
                rs.getString("Address")
        );
    }
}