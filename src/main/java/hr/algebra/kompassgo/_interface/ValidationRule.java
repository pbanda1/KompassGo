package hr.algebra.kompassgo._interface;

// One business rule; throws ValidationException when the item breaks it.
public interface ValidationRule<T> {

    void validate(T item);
}