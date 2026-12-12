package org.nonprofit.communication.adapter.external;

/**
 * ADAPTER pattern (Adaptee): a stand-in for the SendGrid e-mail library.
 *
 * It plays the part of third-party code we cannot edit, so it knows nothing
 * about our {@code CommunicationChannel} or {@code Message}: it takes plain
 * strings, expects an HTML body and answers with an HTTP-style status code
 * instead of throwing. {@code SendGridEmailAdapter} makes it fit our interface.
 *
 * Nothing is sent for real and nothing is printed.
 */
public class SendGridClient {
    /** The request was accepted for delivery. */
    public static final int ACCEPTED = 202;
    /** The request was malformed (bad sender or recipient). */
    public static final int BAD_REQUEST = 400;
    /** The API key was missing. */
    public static final int UNAUTHORIZED = 401;

    private final String apiKey;
    private int mailsAccepted;

    public SendGridClient(String apiKey) {
        this.apiKey = apiKey;
    }

    /**
     * Queues one e-mail.
     *
     * @param from    sender address
     * @param to      recipient address
     * @param subject subject line
     * @param html    the body as HTML
     * @return {@link #ACCEPTED}, {@link #BAD_REQUEST} or {@link #UNAUTHORIZED}
     */
    public int sendMail(String from, String to, String subject, String html) {
        if (apiKey == null || apiKey.isBlank()) {
            return UNAUTHORIZED;
        }
        if (!looksLikeAddress(from) || !looksLikeAddress(to)) {
            return BAD_REQUEST;
        }
        mailsAccepted++;
        return ACCEPTED;
    }

    /** How many e-mails this client has accepted so far. */
    public int getMailsAccepted() {
        return mailsAccepted;
    }

    private static boolean looksLikeAddress(String address) {
        return address != null && address.indexOf('@') > 0;
    }
}
