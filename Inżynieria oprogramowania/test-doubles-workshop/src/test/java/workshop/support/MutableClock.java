package workshop.support;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * A FAKE clock for tests: time stands still until the test moves it forward.
 *
 * java.time.Clock.fixed(...) is enough when the time never changes during a test.
 * When a test needs time to pass ("request a code, then 30 minutes later check it"), use this:
 *
 *     MutableClock clock = MutableClock.at("2026-01-15T10:00:00Z");
 *     service = new SomeService(..., clock);
 *     ...
 *     clock.advance(Duration.ofMinutes(30));
 *
 * Note: Clock is an abstract class from the JDK. We do NOT mock it with Mockito - writing a small
 * fake is simpler and much more readable. (Rule of thumb: don't mock types you don't own.)
 */
public final class MutableClock extends Clock {

    private Instant now;
    private final ZoneId zone;

    public MutableClock(Instant start, ZoneId zone) {
        this.now = start;
        this.zone = zone;
    }

    /** A clock in UTC, starting at the given instant, e.g. "2026-01-15T10:00:00Z". */
    public static MutableClock at(String isoInstant) {
        return new MutableClock(Instant.parse(isoInstant), ZoneOffset.UTC);
    }

    /** A clock in the given time zone (e.g. "Europe/Warsaw"), starting at the given instant. */
    public static MutableClock at(String isoInstant, String zoneId) {
        return new MutableClock(Instant.parse(isoInstant), ZoneId.of(zoneId));
    }

    public void advance(Duration duration) {
        now = now.plus(duration);
    }

    public void setInstant(Instant instant) {
        now = instant;
    }

    @Override
    public Instant instant() {
        return now;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId newZone) {
        return new MutableClock(now, newZone);
    }
}
