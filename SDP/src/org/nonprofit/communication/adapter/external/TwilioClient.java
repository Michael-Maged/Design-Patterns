package org.nonprofit.communication.adapter.external;

/**
 * ADAPTER pattern (Adaptee): a stand-in for the Twilio SMS library.
 *
 * Third-party code we cannot edit: it works with phone numbers and a plain
 * body, and reports the outcome in a {@link TwilioResponse} instead of
 * throwing. {@code TwilioSmsAdapter} makes it fit our interface.
 *
 * Nothing is sent for real and nothing is printed.
 */
public class TwilioClient {
    private final String accountSid;
    private final String fromNumber;
    private int nextId = 1;

    public TwilioClient(String accountSid, String fromNumber) {
        this.accountSid = accountSid;
        this.fromNumber = fromNumber;
    }

    /**
     * Queues one text message.
     *
     * @param toNumber the recipient's phone number
     * @param body     the text to send
     * @return a response whose status is {@code "queued"} or {@code "failed"}
     */
    public TwilioResponse createMessage(String toNumber, String body) {
        if (accountSid == null || accountSid.isBlank()) {
            return new TwilioResponse(null, "failed", toNumber, "Authentication failed");
        }
        if (toNumber == null || toNumber.isBlank()) {
            return new TwilioResponse(null, "failed", toNumber, "A 'To' phone number is required");
        }
        if (body == null || body.isBlank()) {
            return new TwilioResponse(null, "failed", toNumber, "Message body is required");
        }
        String sid = String.format("SM%04d", nextId++);
        return new TwilioResponse(sid, "queued", toNumber, null);
    }

    public String getFromNumber() {
        return fromNumber;
    }
}
