package workshop.exercises.currency;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * EXERCISE 3 (stretch) - Currency converter: make legacy code testable, then test it.
 * Specification: README.html, section "Exercise 3".
 *
 * Step 1 - try it: write a test that converts EUR to PLN with the class as it is. What happens? Why?
 *
 * Step 2 - introduce seams in src/main/java/workshop/exercises/currency/CurrencyConverter.java:
 *   - an interface for "something that gives me a rate" (HttpExchangeRateClient can implement it),
 *   - a java.time.Clock instead of System.currentTimeMillis()  (clock.millis() or clock.instant()),
 *   - a constructor that takes both, plus a no-argument constructor for production:
 *         public CurrencyConverter() { this(new HttpExchangeRateClient(), Clock.systemUTC()); }
 *   Change NOTHING else (no bug fixing yet!) - the existing tests must still pass.
 *
 * Step 3 - test the caching and failure rules with a Mockito mock of your interface and the MutableClock
 *   from workshop.support (time must pass between two conversions). Verify how often the rate is fetched:
 *         verify(rates, times(1)).fetchRate("EUR", "PLN");
 *
 * Run only this class:   ./gradlew test --tests "*CurrencyConverterTest*"
 */
class CurrencyConverterTest {

    // Starter test - this one passes even now: same currency needs no exchange rate.
    // HALF_EVEN ("banker's rounding"): a 5 is rounded towards the EVEN neighbour -> 10.125 becomes 10.12.
    @Test
    void sameCurrencyIsReturnedRoundedToCents() {
        CurrencyConverter converter = new CurrencyConverter();

        assertEquals(new BigDecimal("10.12"), converter.convert(new BigDecimal("10.125"), "EUR", "EUR"));
    }

    // TODO step 1: EUR -> PLN with the class as it is

    // TODO step 3: rate is fetched and used; result is rounded

    // TODO step 3: caching - within 60 minutes, exactly at 60 minutes, per direction

    // TODO step 3: the rate service fails - with and without an expired rate in the cache
}
