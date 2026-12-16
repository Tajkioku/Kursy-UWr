package workshop.exercises.loans;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.temporal.ChronoUnit;

/**
 * EXERCISE 2 - see "Exercise 2: Library reminders" in README.html for the full specification.
 *
 * Test this class against the SPECIFICATION, not against what the code below does.
 * The implementation may contain bugs.
 */
public class LoanReminderJob {

    static final long FEE_PER_DAY_CENTS = 50;
    static final long MAX_FEE_CENTS = 1000;

    private final LoanRepository loans;
    private final MemberNotifier notifier;
    private final Clock clock;

    public LoanReminderJob(LoanRepository loans, MemberNotifier notifier, Clock clock) {
        this.loans = loans;
        this.notifier = notifier;
        this.clock = clock;
    }

    public RunSummary run() {
        LocalDate today = LocalDate.ofInstant(clock.instant(), ZoneOffset.UTC);
        int reminders = 0;
        int overdue = 0;
        int failures = 0;

        for (Loan loan : loans.findUnreturnedLoans()) {
            if (loan.dueDate().isBefore(today)) {
                long days = ChronoUnit.DAYS.between(loan.dueDate(), today);
                long fee = Math.min(days * FEE_PER_DAY_CENTS, MAX_FEE_CENTS);
                overdue++;
                try {
                    notifier.sendOverdueNotice(loan.memberEmail(), loan.bookTitle(), days, fee);
                } catch (RuntimeException e) {
                    failures++;
                }
            } else if (loan.dueDate().isAfter(today) && !loan.dueDate().isAfter(today.plusDays(1))) {
                notifier.sendReminder(loan.memberEmail(), loan.bookTitle(), loan.dueDate());
                reminders++;
            }
        }
        return new RunSummary(reminders, overdue, failures);
    }
}
