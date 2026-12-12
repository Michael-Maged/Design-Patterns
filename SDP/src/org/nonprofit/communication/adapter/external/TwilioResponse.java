package org.nonprofit.communication.adapter.external;

/**
 * ADAPTER pattern (part of the Adaptee): the result object the stand-in
 * Twilio library returns from {@link TwilioClient#createMessage}.
 */
public class TwilioResponse {
    private final String sid;
    private final String status;
    private final String to;
    private final String errorMessage;

    TwilioResponse(String sid, String status, String to, String errorMessage) {
        this.sid = sid;
        this.status = status;
        this.to = to;
        this.errorMessage = errorMessage;
    }

    /** The message id, e.g. {@code SM0001}; null if the request failed. */
    public String getSid() { return sid; }

    /** {@code "queued"} or {@code "failed"}. */
    public String getStatus() { return status; }

    public String getTo() { return to; }

    /** Why the request failed; null if it was queued. */
    public String getErrorMessage() { return errorMessage; }
}
