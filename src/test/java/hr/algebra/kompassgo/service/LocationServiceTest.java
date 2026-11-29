package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo.exception.ValidationException;
import hr.algebra.kompassgo.model.entity.Location;
import hr.algebra.kompassgo.validation.AddressMaxLengthRule;
import hr.algebra.kompassgo.validation.NameMaxLengthRule;
import hr.algebra.kompassgo.validation.NameRequiredRule;
import hr.algebra.kompassgo.validation.UniqueNameRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Tests LocationService without a database, using InMemoryLocationRepository
class LocationServiceTest {

    private static final int USER = 1;
    private static final int OTHER_USER = 2;

    private InMemoryLocationRepository repository;
    private LocationService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryLocationRepository();
        service = new LocationService(repository, List.of(
                new NameRequiredRule(),
                new NameMaxLengthRule(),
                new AddressMaxLengthRule(),
                new UniqueNameRule(repository)
        ));
    }

    @Test
    void addLocation_validInput_savesWithId() {
        Location saved = service.addLocation(USER, "Doma", "Ilica 1");

        assertTrue(saved.getId() > 0);
        assertEquals(1, service.getLocationsForUser(USER).size());
    }

    @Test
    void addLocation_trimsNameAndEmptyAddressBecomesNull() {
        Location saved = service.addLocation(USER, "  Doma  ", "   ");

        assertEquals("Doma", saved.getName());
        assertNull(saved.getAddress());
    }

    @Test
    void addLocation_blankName_throwsAndSavesNothing() {
        ValidationException ex = assertThrows(ValidationException.class,
                () -> service.addLocation(USER, "   ", "Ilica 1"));

        assertEquals("Naziv lokacije je obavezan.", ex.getMessage());
        assertTrue(service.getLocationsForUser(USER).isEmpty());
    }

    @Test
    void addLocation_nameTooLong_throws() {
        assertThrows(ValidationException.class,
                () -> service.addLocation(USER, "a".repeat(101), null));
    }

    @Test
    void addLocation_addressTooLong_throws() {
        assertThrows(ValidationException.class,
                () -> service.addLocation(USER, "Doma", "a".repeat(201)));
    }

    @Test
    void addLocation_sameNameSameUser_throws() {
        service.addLocation(USER, "Doma", null);

        assertThrows(ValidationException.class,
                () -> service.addLocation(USER, "DOMA", null));
    }

    @Test
    void addLocation_sameNameOtherUser_isAllowed() {
        service.addLocation(USER, "Doma", null);

        assertDoesNotThrow(() -> service.addLocation(OTHER_USER, "Doma", null));
    }

    @Test
    void getLocationsForUser_returnsOnlyThatUsersLocations() {
        service.addLocation(USER, "Doma", null);
        service.addLocation(USER, "Posao", null);
        service.addLocation(OTHER_USER, "Teretana", null);

        assertEquals(2, service.getLocationsForUser(USER).size());
        assertEquals(1, service.getLocationsForUser(OTHER_USER).size());
    }

    @Test
    void updateLocation_keepingOwnName_isAllowed() {
        Location doma = service.addLocation(USER, "Doma", "Ilica 1");

        service.updateLocation(new Location(doma.getId(), USER, "Doma", "Vukovarska 5"));

        assertEquals("Vukovarska 5", repository.findById(doma.getId()).orElseThrow().getAddress());
    }

    @Test
    void updateLocation_toNameOfAnotherLocation_throws() {
        service.addLocation(USER, "Doma", null);
        Location posao = service.addLocation(USER, "Posao", null);

        assertThrows(ValidationException.class,
                () -> service.updateLocation(new Location(posao.getId(), USER, "doma", null)));
    }

    @Test
    void deleteLocation_removesIt() {
        Location doma = service.addLocation(USER, "Doma", null);

        service.deleteLocation(doma.getId());

        assertTrue(service.getLocationsForUser(USER).isEmpty());
    }
}