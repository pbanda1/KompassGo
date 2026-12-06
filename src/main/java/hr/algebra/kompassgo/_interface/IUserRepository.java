package hr.algebra.kompassgo._interface;

import hr.algebra.kompassgo.model.entity.User;

import java.util.Optional;


public interface IUserRepository extends ICrud<User, Integer> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
}
