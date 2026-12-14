package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.IUserRepository;
import hr.algebra.kompassgo.exception.EmailAlreadyExistsException;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.model.enums.Role;
import hr.algebra.kompassgo.util.PasswordUtility;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// UNIT test: UserService alone. The repository is a Mockito mock, so no database is used
// and we decide what the "database" answers in every test.
@ExtendWith(MockitoExtension.class)
class UserServiceMockTest {

    @Mock
    private IUserRepository userRepository;      // fake repository, controlled by the test

    @InjectMocks
    private UserService userService;             // real UserService, gets the mock through its constructor

    @Captor
    private ArgumentCaptor<User> savedUser;      // catches the User that the service passes to save()

    @Test
    void registerNormalizesEmailHashesPasswordAndSaves() {
        when(userRepository.existsByEmail("ivo@test.com")).thenReturn(false);

        User result = userService.register(" Ivo ", " Ivić ", "  Ivo@Test.com ", "Secret123!");

        verify(userRepository).save(savedUser.capture());
        User saved = savedUser.getValue();
        assertSame(result, saved);
        assertEquals("Ivo", saved.getFirstName());
        assertEquals("Ivić", saved.getLastName());
        assertEquals("ivo@test.com", saved.getEmail());
        assertEquals(Role.USER, saved.getRole());
        assertNotEquals("Secret123!", saved.getPasswordHash());
        assertTrue(PasswordUtility.verify("Secret123!", saved.getPasswordHash()));
    }

    @Test
    void registerWithExistingEmailThrowsAndDoesNotSave() {
        when(userRepository.existsByEmail("ivo@test.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> userService.register("Ivo", "Ivić", "IVO@test.com", "Secret123!"));

        verify(userRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource(value = {
            "NULL, Ivić, ivo@test.com, Secret123!",
            "Ivo,  '',   ivo@test.com, Secret123!",
            "Ivo,  Ivić, '  ',         Secret123!",
            "Ivo,  Ivić, ivo@test.com, NULL"
    }, nullValues = "NULL")
    void registerRejectsEmptyFieldsBeforeTouchingTheRepository(String first, String last, String email, String pw) {
        //provjerava da test baci illegal argument exception
        assertThrows(IllegalArgumentException.class, () -> userService.register(first, last, email, pw));

        verifyNoInteractions(userRepository);
    }

    @Test
    void authenticateReturnsUserWhenPasswordMatches() {
        User ana = new User("Ana", "Horvat", "ana@test.com", PasswordUtility.hash("Lozinka123!"));
        when(userRepository.findByEmail("ana@test.com")).thenReturn(Optional.of(ana));

        assertEquals(Optional.of(ana), userService.authenticate("ana@test.com", "Lozinka123!"));
    }

    @Test
    void authenticateReturnsEmptyForWrongPassword() {
        User ana = new User("Ana", "Horvat", "ana@test.com", PasswordUtility.hash("Lozinka123!"));
        when(userRepository.findByEmail("ana@test.com")).thenReturn(Optional.of(ana));

        assertTrue(userService.authenticate("ana@test.com", "wrong").isEmpty());
    }

    @Test
    void authenticateReturnsEmptyForUnknownEmail() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());

        assertTrue(userService.authenticate("nobody@test.com", "Secret123!").isEmpty());
    }

    @Test
    void constructorRejectsNullRepository() {
        assertThrows(IllegalArgumentException.class, () -> new UserService(null));
    }

    @Test
    void getInstanceAlwaysReturnsTheSameObject() {
        assertSame(UserService.getInstance(), UserService.getInstance());
    }
}