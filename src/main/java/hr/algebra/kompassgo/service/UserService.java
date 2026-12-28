package hr.algebra.kompassgo.service;

import hr.algebra.kompassgo._interface.IUserRepository;
import hr.algebra.kompassgo.exception.EmailAlreadyExistsException;
import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.repository.UserRepository;
import hr.algebra.kompassgo.util.PasswordUtility;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Locale;

import java.util.Optional;


public final class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);


    private final IUserRepository userRepository;


    public UserService(IUserRepository userRepository) {
        if (userRepository == null) {
            throw new IllegalArgumentException("userRepository must not be null");
        }
        this.userRepository = userRepository;
    }


private static final class Holder {
    private static final UserService INSTANCE = new UserService(UserRepository.getInstance());
}

    public static UserService getInstance() {
        return Holder.INSTANCE;
    }

    public User register(String firstName, String lastName, String email, String plainPassword) {
        requireNotBlank(firstName, "First name");
        requireNotBlank(lastName, "Last name");
        requireNotBlank(email, "E-mail");
        requireNotBlank(plainPassword, "Password");
        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new EmailAlreadyExistsException(normalizedEmail);
        }

        String passwordHash = PasswordUtility.hash(plainPassword);
        User user = new User(firstName.trim(), lastName.trim(), normalizedEmail, passwordHash);
        userRepository.save(user);

        log.info("User registered: {}", normalizedEmail);
        return user;
    }

    public Optional<User> authenticate(String email, String plainPassword) {
        return userRepository.findByEmail(email)
                .filter(user -> PasswordUtility.verify(plainPassword, user.getPasswordHash()));
    }

    private static void requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
    }
}