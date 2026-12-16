package workshop.exercises.loans;

import java.time.LocalDate;

/** Dependency: sends e-mails to library members. Any method may throw a RuntimeException (e.g. mail server down). */
public interface MemberNotifier {

    void sendReminder(String memberEmail, String bookTitle, LocalDate dueDate);

    void sendOverdueNotice(String memberEmail, String bookTitle, long daysOverdue, long feeCents);
}
