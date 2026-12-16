package workshop.exercises.loans;

import java.time.LocalDate;

/** A book a library member has borrowed and not yet returned. */
public record Loan(String loanId, String memberEmail, String bookTitle, LocalDate dueDate) {}
