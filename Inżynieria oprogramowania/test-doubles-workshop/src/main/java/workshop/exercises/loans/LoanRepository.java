package workshop.exercises.loans;

import java.util.List;

/** Dependency: the library database. */
public interface LoanRepository {

    /** All loans whose book has not been returned yet (any due date: past, today or future). */
    List<Loan> findUnreturnedLoans();
}
