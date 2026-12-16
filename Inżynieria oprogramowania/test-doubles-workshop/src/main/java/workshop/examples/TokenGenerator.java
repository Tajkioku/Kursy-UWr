package workshop.examples;

/** Dependency: produces a new random, unguessable code. Random = not repeatable, so tests replace it. */
public interface TokenGenerator {

    String newCode();
}
