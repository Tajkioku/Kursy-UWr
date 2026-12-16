package workshop.exercises.loans;

/** What one run of the job did. Only messages that were actually sent are counted as sent. */
public record RunSummary(int remindersSent, int overdueNoticesSent, int failures) {}
