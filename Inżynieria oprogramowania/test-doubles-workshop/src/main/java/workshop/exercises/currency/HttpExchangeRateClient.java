package workshop.exercises.currency;

import java.math.BigDecimal;

/**
 * Talks to an external exchange-rate web service. There is no network in this workshop, so it always fails.
 * Do not change what fetchRate() does (imagine it was written by another team). You MAY let this class
 * implement an interface of yours.
 */
public class HttpExchangeRateClient {

    /** How many units of {@code to} you get for one unit of {@code from}, e.g. EUR -> PLN = 4.2731. */
    public BigDecimal fetchRate(String from, String to) {
        throw new IllegalStateException(
                "no network in the workshop: this would call https://rates.example.com/latest?from=" + from + "&to=" + to);
    }
}
