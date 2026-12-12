package org.nonprofit.communication.adapter;

import org.nonprofit.communication.adapter.external.SendGridClient;
import org.nonprofit.communication.decorator.FooterDecorator;
import org.nonprofit.communication.decorator.MessageContent;
import org.nonprofit.communication.decorator.SignatureDecorator;
import org.nonprofit.communication.model.Message;
import org.nonprofit.communication.strategy.CommunicationChannel;

/**
 * ADAPTER pattern (Adapter): lets the SendGrid library act as our e-mail
 * {@link CommunicationChannel} (the Target).
 *
 * It wraps a {@link SendGridClient} (the Adaptee) and translates:
 * {@code send(Message)} becomes {@code sendMail(from, to, subject, html)}, the
 * plain body becomes HTML, and a refused status code becomes the
 * {@link IllegalArgumentException} the rest of our code expects.
 */
public class SendGridEmailAdapter implements CommunicationChannel {
    private final SendGridClient client;
    private final String fromAddress;

    public SendGridEmailAdapter(SendGridClient client, String fromAddress) {
        this.client = client;
        this.fromAddress = fromAddress;
    }

    @Override
    public String send(Message message) {
        String address = message.getRecipient().getEmail();
        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException(message.getRecipient().getName() + " has no e-mail address");
        }
        int status = client.sendMail(fromAddress, address, message.getSubject(), toHtml(message.getBody()));
        if (status != SendGridClient.ACCEPTED) {
            throw new IllegalArgumentException("SendGrid refused the e-mail to " + address + " (status " + status + ")");
        }
        StringBuilder text = new StringBuilder("    [EMAIL via SendGrid to " + address + "] Subject: "
                + message.getSubject());
        for (String line : message.getBody().split("\n")) {
            text.append("\n        ").append(line);
        }
        return text.toString();
    }

    @Override
    public String name() {
        return "Email (SendGrid)";
    }

    /** E-mail carries a signature and the legal footer. */
    @Override
    public MessageContent decorate(MessageContent content, String organisation) {
        return new FooterDecorator(new SignatureDecorator(content, organisation));
    }

    /** SendGrid wants HTML: escape the text and keep the line breaks. */
    static String toHtml(String body) {
        String escaped = body.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        return "<p>" + escaped.replace("\n", "<br>") + "</p>";
    }
}
