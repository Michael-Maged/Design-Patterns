package org.nonprofit.communication.adapter;

import org.nonprofit.communication.adapter.external.TwilioClient;
import org.nonprofit.communication.adapter.external.TwilioResponse;
import org.nonprofit.communication.model.Message;
import org.nonprofit.communication.strategy.CommunicationChannel;

/**
 * ADAPTER pattern (Adapter): lets the Twilio library act as our SMS
 * {@link CommunicationChannel} (the Target).
 *
 * It wraps a {@link TwilioClient} (the Adaptee) and translates:
 * {@code send(Message)} becomes {@code createMessage(toNumber, body)}, the
 * body is cut to one 160-character text, and a {@code "failed"}
 * {@link TwilioResponse} becomes the {@link IllegalArgumentException} the rest
 * of our code expects.
 */
public class TwilioSmsAdapter implements CommunicationChannel {
    static final int MAX_LENGTH = 160;

    private final TwilioClient client;

    public TwilioSmsAdapter(TwilioClient client) {
        this.client = client;
    }

    @Override
    public String send(Message message) {
        String number = message.getRecipient().getPhone();
        if (number == null || number.isBlank()) {
            throw new IllegalArgumentException(message.getRecipient().getName() + " has no phone number");
        }
        String text = message.getBody().replace("\n", " ");
        if (text.length() > MAX_LENGTH) {
            text = text.substring(0, MAX_LENGTH - 3) + "...";
        }
        TwilioResponse response = client.createMessage(number, text);
        if (!"queued".equals(response.getStatus())) {
            throw new IllegalArgumentException("Twilio refused the SMS to " + number + ": "
                    + response.getErrorMessage());
        }
        return "    [SMS via Twilio to " + number + "] " + text;
    }

    @Override
    public String name() {
        return "SMS (Twilio)";
    }
}
