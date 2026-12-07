package hr.algebra.kompassgo.facade;

import hr.algebra.kompassgo.model.entity.User;
import hr.algebra.kompassgo.model.enums.RegistrationField;
import hr.algebra.kompassgo.repository.UserRepository;

import java.util.Map;

public record RegistrationResult(User user, Map<RegistrationField,String> errors) {

    public RegistrationResult {
        errors = Map.copyOf(errors);
        //radim nepromjenjivu kopiju mape grešaka
    }
    public static RegistrationResult success(User user) {
        return new RegistrationResult(user, Map.of());
    }

    public static RegistrationResult failure(Map<RegistrationField, String> errors) {
        return new RegistrationResult(null, errors);
    }

    public boolean isSuccess() {
        return errors.isEmpty();
    }
}
