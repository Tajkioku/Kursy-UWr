package workshop.exercises.currency;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * EXERCISE 3 (stretch) - see "Exercise 3: Currency converter" in README.html.
 *
 * This is "legacy code": it creates its own dependency (new HttpExchangeRateClient()) and reads the system clock
 * (System.currentTimeMillis()). That makes it impossible to unit-test as it is - try it!
 *
 * Your job:
 *   1. Make it testable WITHOUT changing its behaviour: introduce seams (an interface for the rate source,
 *      a java.time.Clock) and pass them in through a constructor. Keep a no-argument constructor that uses
 *      the real HttpExchangeRateClient and the system clock, so production code does not have to change.
 *   2. Test it against the specification. The implementation may contain bugs.
 */
public class CurrencyConverter {

    private static final long CACHE_MILLIS = 60 * 60 * 1000; // 60 minutes

    private record CachedRate(BigDecimal rate, long fetchedAtMillis) {}

    private final Map<String, CachedRate> cache = new HashMap<>();

    public BigDecimal convert(BigDecimal amount, String from, String to) {
        if (amount.signum() < 0) {
            throw new IllegalArgumentException("amount must not be negative");
        }
        if (from.equals(to)) {
            return amount.setScale(2, RoundingMode.HALF_EVEN);
        }
        return amount.multiply(rate(from, to)).setScale(2, RoundingMode.HALF_EVEN);
    }

    private BigDecimal rate(String from, String to) {
        String key = from.compareTo(to) < 0 ? from + "/" + to : to + "/" + from;
        CachedRate cached = cache.get(key);
        long now = System.currentTimeMillis();
        if (cached != null && now - cached.fetchedAtMillis() <= CACHE_MILLIS) {
            return cached.rate();
        }
        try {
            BigDecimal fresh = new HttpExchangeRateClient().fetchRate(from, to);
            cache.put(key, new CachedRate(fresh, now));
            return fresh;
        } catch (RuntimeException e) {
            throw new RateUnavailableException("no rate for " + from + "/" + to, e);
        }
    }
}
