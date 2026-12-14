package hr.algebra.kompassgo.repository;

import hr.algebra.kompassgo.exception.RepositoryException;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.util.DatabaseUtility;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.MockedStatic;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

// UNIT test with mocks: what happens when the database fails?
// A real H2 database is hard to break on purpose, so DatabaseUtility.getConnection() (a static method)
// is replaced with mockStatic and returns a mock Connection that throws SQLException.
class UserRepositoryErrorTest {

    private final UserRepository repository = UserRepository.getInstance();
    private MockedStatic<DatabaseUtility> database;

    // namjerno pokvari bazu prije testa
    @BeforeEach
    void setUp() throws SQLException {
        //fake jdbc connection
        Connection brokenConnection = mock(Connection.class);
        //ovdje glumim da je baza pala kad se pozove prepare statement
        when(brokenConnection.prepareStatement(anyString())).thenThrow(new SQLException("database down"));
        when(brokenConnection.prepareStatement(anyString(), anyInt())).thenThrow(new SQLException("database down"));
        //privemeno preuzmem sve statičke metode, jer je getConn.. static method, i sad kad repo pozove
        //db.getConn... dobije moju pokvarenu konekciju
        database = mockStatic(DatabaseUtility.class);
        database.when(DatabaseUtility::getConnection).thenReturn(brokenConnection);
    }

    @AfterEach
    void tearDown() {
        database.close();   // very important: give the real DatabaseUtility back to the other tests
    }

    @Test
    void everyQueryWrapsSQLExceptionInRepositoryException() {
        User user = new User(1, "Ana", "Horvat", "ana@test.com", "hash", "USER", "CAR", null);

        assertWrapped(() -> repository.existsByEmail("ana@test.com"));
        assertWrapped(repository::findAll);
        assertWrapped(() -> repository.findById(1));
        assertWrapped(() -> repository.findByEmail("ana@test.com"));
        assertWrapped(() -> repository.save(user));
        assertWrapped(() -> repository.update(user));
        assertWrapped(() -> repository.deleteById(1));
    }

    //exec call je komad koda koji predam metodi
    private static void assertWrapped(Executable call) {
        RepositoryException e = assertThrows(RepositoryException.class, call);
        assertInstanceOf(SQLException.class, e.getCause());
        //e.getCause() postaje SQL execption
    }
}