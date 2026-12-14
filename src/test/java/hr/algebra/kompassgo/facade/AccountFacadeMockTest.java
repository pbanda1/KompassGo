package hr.algebra.kompassgo.facade;

import hr.algebra.kompassgo.exception.EmailAlreadyExistsException;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.model.enums.RegistrationField;
import hr.algebra.kompassgo.service.UserService;
import hr.algebra.kompassgo.session.UserSession;
import hr.algebra.kompassgo.validation.RegistrationForm;
import hr.algebra.kompassgo.validation.RegistrationValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

// UNIT test: only the order of steps inside the Facade. Validator, service and session are mocks,
// so the test does not depend on validation rules, BCrypt or the database.
@ExtendWith(MockitoExtension.class)
class AccountFacadeMockTest {

    @Mock private RegistrationValidator validator;
    @Mock private UserService userService;
    @Mock private UserSession session;

    @InjectMocks
    private AccountFacade facade;

    private final RegistrationForm form =
            new RegistrationForm("Ivo", "Ivić", "ivo@test.com", "Secret123!", "Secret123!");
    private final User ivo = new User("Ivo", "Ivić", "ivo@test.com", "hash");

    @Test
    void registerWithValidationErrorsStopsBeforeTheService() {
        when(validator.validate(form)).thenReturn(Map.of(RegistrationField.EMAIL, "Neispravan e-mail"));

        RegistrationResult result = facade.register(form);

        assertFalse(result.isSuccess());
        assertEquals("Neispravan e-mail", result.errors().get(RegistrationField.EMAIL));
        verifyNoInteractions(userService, session);
    }

    @Test
    void registerSavesTheUserAndThenLogsHimIn() {
        when(validator.validate(form)).thenReturn(Map.of());
        when(userService.register("Ivo", "Ivić", "ivo@test.com", "Secret123!")).thenReturn(ivo);

        RegistrationResult result = facade.register(form);

        assertTrue(result.isSuccess());
        assertSame(ivo, result.user());
        var order = inOrder(userService, session);
        order.verify(userService).register("Ivo", "Ivić", "ivo@test.com", "Secret123!");
        order.verify(session).login(ivo);
    }

    @Test
    void registerWithTakenEmailReturnsEmailErrorAndDoesNotLogIn() {
        when(validator.validate(form)).thenReturn(Map.of());
        when(userService.register("Ivo", "Ivić", "ivo@test.com", "Secret123!"))
                .thenThrow(new EmailAlreadyExistsException("ivo@test.com"));

        RegistrationResult result = facade.register(form);

        assertFalse(result.isSuccess());
        //assertTrue provjerava da je greška zapisana u polju email
        assertTrue(result.errors().containsKey(RegistrationField.EMAIL));
        //provjerava da korisnik nije prijavljen
        verify(session, never()).login(any());
    }

    @Test
    void loginNormalizesEmailAndStartsTheSession() {
        when(userService.authenticate("ivo@test.com", "Secret123!")).thenReturn(Optional.of(ivo));

        Optional<User> result = facade.login("  IVO@test.com ", "Secret123!");

        assertEquals(Optional.of(ivo), result);
        verify(session).login(ivo);
    }

    @Test
    void loginWithWrongPasswordDoesNotStartTheSession() {
        when(userService.authenticate("ivo@test.com", "wrong")).thenReturn(Optional.empty());

        assertTrue(facade.login("ivo@test.com", "wrong").isEmpty());
        verify(session, never()).login(any());
    }

    @Test
    void loginWithEmptyInputDoesNotCallTheService() {
        assertTrue(facade.login(null, "Secret123!").isEmpty());
        assertTrue(facade.login("  ", "Secret123!").isEmpty());
        assertTrue(facade.login("ivo@test.com", null).isEmpty());
        assertTrue(facade.login("ivo@test.com", "").isEmpty());

        verifyNoInteractions(userService, session);
    }

    @Test
    void logoutAndCurrentUserAreDelegatedToTheSession() {
        when(session.getCurrentUser()).thenReturn(Optional.of(ivo));

        facade.logout();

        verify(session).logout();
        assertEquals(Optional.of(ivo), facade.getCurrentUser());
    }

    @Test
    void constructorRejectsMissingDependencies() {
        assertThrows(IllegalArgumentException.class, () -> new AccountFacade(null, userService, session));
        assertThrows(IllegalArgumentException.class, () -> new AccountFacade(validator, null, session));
        assertThrows(IllegalArgumentException.class, () -> new AccountFacade(validator, userService, null));
    }

    @Test
    void createDefaultBuildsAFacade() {
        assertNotNull(AccountFacade.createDefault());
    }
}
