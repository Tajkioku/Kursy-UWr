package workshop.exercises.loans;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * EXERCISE 2 - Library reminders. Specification: README.html, section "Exercise 2".
 *
 * This class is all about TIME. You control "today" with the clock:
 *     Clock clock = Clock.fixed(Instant.parse("2026-03-10T09:00:00Z"), ZoneId.of("Europe/Warsaw"));
 *
 * Suggested steps:
 *  1. Partition the due date relative to "today": far future, tomorrow, today, yesterday, long ago... Boundaries?
 *  2. For each class: stub the repository to return one loan, run the job, verify the right message (or none!)
 *     and assert the summary.
 *  3. Error guessing on time: what is "today" just after midnight in the library's time zone?
 *     (Warsaw is UTC+1 in winter, UTC+2 in summer.)
 *  4. Failure paths: what if the notifier throws for one member - what happens to the other members?
 *
 * Useful:
 *   doThrow(new RuntimeException("smtp down")).when(notifier).sendReminder(eq("a@x.com"), any(), any());
 *
 * Run only this class:   ./gradlew test --tests "*LoanReminderJobTest*"
 */
@ExtendWith(MockitoExtension.class)
class LoanReminderJobTest {

    static final ZoneId WARSAW = ZoneId.of("Europe/Warsaw");

    @Mock LoanRepository loans;
    @Mock MemberNotifier notifier;

    // Starter test - this one passes. Use it as a template.
    @Test
    void loanOverdueByThreeDaysGetsANoticeWithAFee() {
        // "today" is 10 March 2026 in Warsaw (09:00 UTC = 10:00 Warsaw)
        Clock clock = Clock.fixed(Instant.parse("2026-03-10T09:00:00Z"), WARSAW);
        when(loans.findUnreturnedLoans())
                .thenReturn(List.of(new Loan("L1", "ann@example.com", "Dune", LocalDate.of(2026, 3, 7))));
        LoanReminderJob job = new LoanReminderJob(loans, notifier, clock);

        RunSummary summary = job.run();

        verify(notifier).sendOverdueNotice("ann@example.com", "Dune", 3, 150);
        assertEquals(new RunSummary(0, 1, 0), summary);
    }

    // TODO due far in the future -> nothing sent

    // TODO due tomorrow / due today -> reminder

    // TODO overdue: 1 day, around the fee cap

    // TODO several loans in one run

    // TODO "today" near midnight in Warsaw

    // TODO the notifier fails for one loan
}
