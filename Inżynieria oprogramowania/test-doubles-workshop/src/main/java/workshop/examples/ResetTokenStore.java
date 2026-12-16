package workshop.examples;

import java.util.Optional;

/** Dependency: where issued reset tokens are kept (in production: a database table or a cache like Redis). */
public interface ResetTokenStore {

    void save(ResetToken token);

    Optional<ResetToken> findByCode(String code);
}
