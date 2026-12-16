package workshop.examples;

/** Dependency: sends e-mails (in production: an SMTP server or an e-mail API). A side effect we cannot "see" in a test. */
public interface EmailSender {

    void send(String to, String subject, String body);
}
