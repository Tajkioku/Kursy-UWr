package workshop.exercises;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * EXERCISE 1 - Parking fee. Specification: README.html, section "Exercise 1".
 *
 * Turn the test scenarios you designed in part 1 into tests.
 * Expected values must come from the SPECIFICATION (calculate them by hand), never from running the code.
 *
 * Suggested steps:
 *  1. Equivalence classes of the input "minutes": invalid (negative), grace period, charged, too long.
 *  2. Boundary values of every class: where exactly does each class start and end?
 *     (hint: there are boundaries around 0, 15, 60, the daily cap, 24 hours and 30 days)
 *  3. Weekday vs. weekend: which rules depend on it and which do not?
 *  4. Combinations: what happens after the first full day?
 *
 * Run only this class:   ./gradlew test --tests "*ParkingFee*"
 */
class ParkingFeeCalculatorTest {

    private final ParkingFeeCalculator calculator = new ParkingFeeCalculator();

    // Starter test - this one passes. Use it as a template.
    @Test
    void parkingForZeroMinutesIsFree() {
        int fee = calculator.calculateFeeCents(0, false);

        assertEquals(0, fee);
    }

    // Starter table - extend it with your own rows (minutes, weekend, expected fee in cents).
    @ParameterizedTest(name = "{0} min, weekend={1} -> {2} cents", quoteTextArguments = false)
    @CsvSource({
            "60, false, 400",
            "60, true,  250",
            // TODO add rows for your boundary values here
    })
    void feeTable(int minutes, boolean weekend, int expectedFeeCents) {
        assertEquals(expectedFeeCents, calculator.calculateFeeCents(minutes, weekend));
    }

    // TODO invalid inputs: which values must be rejected? Use assertThrows (see Example1).

    // TODO the daily cap - when is it reached on a weekday? And on a weekend?

    // TODO stays longer than one day.
}
