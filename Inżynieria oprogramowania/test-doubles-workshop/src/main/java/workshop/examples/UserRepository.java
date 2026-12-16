package workshop.examples;

import java.util.Optional;

/** Dependency: where users are stored. In production this would talk to a database. */
public interface UserRepository {

    /** Returns the user with this e-mail address, or Optional.empty() if there is none. */
    Optional<User> findByEmail(String email);
}
