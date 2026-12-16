package workshop.examples;

/** A registered user. A "record" is a small immutable data class: fields, constructor, getters, equals() are generated. */
public record User(String id, String email, String name) {}
