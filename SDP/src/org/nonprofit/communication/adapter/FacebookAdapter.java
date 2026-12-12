package org.nonprofit.communication.adapter;

import java.util.Map;

import org.nonprofit.communication.adapter.external.FacebookGraphApi;
import org.nonprofit.communication.decorator.MessageContent;
import org.nonprofit.communication.decorator.SignatureDecorator;
import org.nonprofit.communication.model.Message;
import org.nonprofit.communication.strategy.CommunicationChannel;

/**
 * ADAPTER pattern (Adapter): lets the Facebook Graph API act as our social
 * media {@link CommunicationChannel} (the Target).
 *
 * It wraps a {@link FacebookGraphApi} (the Adaptee) and translates:
 * {@code send(Message)} becomes {@code postToPage(pageId, payload)} with the
 * body and a tag for the recipient packed into the payload map, and an
 * {@code "error"} in the reply becomes the {@link IllegalArgumentException}
 * the rest of our code expects.
 */
public class FacebookAdapter implements CommunicationChannel {
    private final FacebookGraphApi api;
    private final String pageId;

    public FacebookAdapter(FacebookGraphApi api, String pageId) {
        this.api = api;
        this.pageId = pageId;
    }

    @Override
    public String send(Message message) {
        String handle = "@" + message.getRecipient().getName().replace(" ", "");
        String body = message.getBody().replace("\n", " ");
        Map<String, String> reply = api.postToPage(pageId, Map.of("message", body, "tags", handle));
        if (reply.containsKey("error")) {
            throw new IllegalArgumentException("Facebook refused the post for "
                    + message.getRecipient().getName() + ": " + reply.get("error"));
        }
        return "    [FACEBOOK post " + reply.get("id") + "] " + handle + " " + body;
    }

    @Override
    public String name() {
        return "Social (Facebook)";
    }

    /** A public post carries the signature only. */
    @Override
    public MessageContent decorate(MessageContent content, String organisation) {
        return new SignatureDecorator(content, organisation);
    }
}
