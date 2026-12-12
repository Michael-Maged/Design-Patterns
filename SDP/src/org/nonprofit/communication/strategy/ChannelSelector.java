package org.nonprofit.communication.strategy;

import java.util.List;

import org.nonprofit.communication.adapter.FacebookAdapter;
import org.nonprofit.communication.adapter.SendGridEmailAdapter;
import org.nonprofit.communication.adapter.TwilioSmsAdapter;
import org.nonprofit.communication.adapter.external.FacebookGraphApi;
import org.nonprofit.communication.adapter.external.SendGridClient;
import org.nonprofit.communication.adapter.external.TwilioClient;
import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.core.model.Person;

/**
 * Chooses the channel (STRATEGY) for a recipient from their preferred
 * contact method. If that method has no address on file it falls back to
 * whichever one does, e-mail first.
 *
 * ADAPTER pattern (client side): the channels handed out are adapters around
 * the SendGrid, Twilio and Facebook libraries. They are typed only as
 * {@link CommunicationChannel}, so nothing that uses this selector knows a
 * third-party library is behind them.
 */
public class ChannelSelector {
    private final CommunicationChannel email =
            new SendGridEmailAdapter(new SendGridClient("SG.demo-key"), "no-reply@nonprofit.org");
    private final CommunicationChannel sms =
            new TwilioSmsAdapter(new TwilioClient("AC-demo-account", "+201000000000"));
    private final CommunicationChannel social =
            new FacebookAdapter(new FacebookGraphApi("demo-page-token"), "NonProfitPage");

    /** Every channel on offer (one adapter per provider), e-mail first. */
    public List<CommunicationChannel> channels() {
        return List.of(email, sms, social);
    }

    /** The channel for a menu choice or a recipient preference. */
    public CommunicationChannel channelFor(ContactPreference preference) {
        switch (preference) {
            case SMS:
                return sms;
            case SOCIAL_MEDIA:
                return social;
            default:
                return email;
        }
    }

    /** @return the channel to use for this person, or null if they cannot be reached */
    public CommunicationChannel channelFor(Person person) {
        ContactPreference preference = person.getPreferredContact() == null
                ? ContactPreference.EMAIL : person.getPreferredContact();
        if (canUse(person, preference)) {
            return channelFor(preference);
        }
        for (ContactPreference other : ContactPreference.values()) {
            if (canUse(person, other)) {
                return channelFor(other);
            }
        }
        return null;
    }

    private static boolean canUse(Person person, ContactPreference preference) {
        switch (preference) {
            case EMAIL:
                return person.getEmail() != null && !person.getEmail().isBlank();
            case SMS:
                return person.getPhone() != null && !person.getPhone().isBlank();
            default:
                return true;
        }
    }
}
