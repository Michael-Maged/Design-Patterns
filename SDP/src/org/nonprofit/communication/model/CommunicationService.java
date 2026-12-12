package org.nonprofit.communication.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.nonprofit.core.model.Audience;
import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.core.observer.EventBus;
import org.nonprofit.core.model.Person;
import org.nonprofit.core.observer.SystemEvent;
import org.nonprofit.core.observer.SystemEventType;
import org.nonprofit.core.observer.SystemObserver;
import org.nonprofit.communication.strategy.ChannelSelector;
import org.nonprofit.communication.strategy.CommunicationChannel;
import org.nonprofit.communication.mvc.CommunicationController;
import org.nonprofit.communication.decorator.MessageContent;
import org.nonprofit.communication.decorator.PlainContent;
import org.nonprofit.communication.decorator.UrgentTagDecorator;

/**
 * Entry point of the Communication module (the Communication screen, {@link CommunicationController}, calls this).
 *
 * OBSERVER pattern (concrete observer): subscribes to every topic on the
 * {@link EventBus} and turns each system event into messages.
 * STRATEGY pattern (client): sends each message through the channel picked
 * by {@link ChannelSelector}, or through one channel forced by the caller.
 * DECORATOR pattern (client): builds the message text from stacked
 * {@link MessageContent} decorators.
 *
 * Nothing is printed here (model class): every delivery and every skipped
 * recipient is kept as text in an outbox, and the view that runs the screen
 * shows it after {@link #takeOutput()}.
 */
public class CommunicationService implements SystemObserver {
    /** Who {@link #testChannel} writes to: has an address for every channel. */
    private static final Person TEST_CONTACT = new TestContact();

    private final String organisation;
    private final ChannelSelector selector = new ChannelSelector();
    private final List<SentMessage> log = new ArrayList<>();
    /** Lines not yet shown by a view: what each channel delivered, and who was skipped. */
    private final List<String> outbox = new ArrayList<>();

    public CommunicationService(String organisation) {
        this.organisation = organisation;
        EventBus bus = EventBus.getInstance();
        for (SystemEventType type : SystemEventType.values()) {
            bus.subscribe(type, this);
        }
    }

    /** Called by the {@link EventBus}. A null recipient means "everyone in the source's audience". */
    @Override
    public void onEvent(SystemEvent event) {
        boolean urgent = event.getType() == SystemEventType.URGENT_NEED
                || event.getType() == SystemEventType.EVENT_CANCELLED;
        String subject = subjectFor(event.getType());
        if (event.getRecipient() != null) {
            send(event.getRecipient(), subject, event.getMessage(), urgent, null);
        } else if (event.getSource() instanceof Audience) {
            broadcast(((Audience) event.getSource()).getAudience(), subject, event.getMessage(), urgent);
        }
    }

    /** Sends one text to many people, each on their preferred channel. @return how many were reached */
    public int broadcast(Collection<? extends Person> recipients, String subject, String text, boolean urgent) {
        return broadcast(recipients, subject, text, urgent, null);
    }

    /** As above, but every message goes through {@code forced} (null = each person's preference). */
    public int broadcast(Collection<? extends Person> recipients, String subject, String text, boolean urgent,
            ContactPreference forced) {
        int reached = 0;
        for (Person person : recipients) {
            if (send(person, subject, text, urgent, forced)) {
                reached++;
            }
        }
        return reached;
    }

    /** @return true if the message was sent, false if the person has no usable contact details */
    public boolean send(Person recipient, String subject, String text, boolean urgent, ContactPreference forced) {
        CommunicationChannel channel = forced != null ? selector.channelFor(forced) : selector.channelFor(recipient);
        if (channel == null) {
            outbox.add("    [skipped] " + recipient.getName() + " has no contact details");
            return false;
        }
        String delivered;
        try {
            delivered = channel.send(new Message(recipient, subject, compose(text, urgent, channel)));
        } catch (IllegalArgumentException e) {
            outbox.add("    [skipped] " + e.getMessage());
            return false;
        }
        outbox.addAll(List.of(delivered.split("\n")));
        log.add(new SentMessage(LocalDateTime.now(), channel.name(), recipient.getName(), subject));
        return true;
    }

    /**
     * ADAPTER in use: sends a sample message through the provider behind one
     * channel (SendGrid, Twilio or Facebook) to a built-in test contact, so an
     * admin can check it works. It is logged like any other message.
     *
     * @return true if the provider accepted it
     */
    public boolean testChannel(ContactPreference channel) {
        if (channel == null) {
            throw new IllegalArgumentException("Choose a channel to test");
        }
        return send(TEST_CONTACT, "Channel test",
                "This is a test message from the admin page. No action needed.", false, channel);
    }

    /** The channel used for a contact method, with its provider, e.g. EMAIL to "Email (SendGrid)". */
    public String channelNameFor(ContactPreference channel) {
        return selector.channelFor(channel).name();
    }

    /** Names of the channels on offer, each with its provider, e.g. "Email (SendGrid)". */
    public List<String> channelNames() {
        List<String> names = new ArrayList<>();
        for (CommunicationChannel channel : selector.channels()) {
            names.add(channel.name());
        }
        return names;
    }

    /**
     * DECORATOR in use: tag if urgent, then whatever the channel adds (signature,
     * legal footer). The channel is used only through its interface (STRATEGY).
     */
    String compose(String text, boolean urgent, CommunicationChannel channel) {
        MessageContent content = new PlainContent(text);
        if (urgent) {
            content = new UrgentTagDecorator(content);
        }
        return channel.decorate(content, organisation).render();
    }

    public List<SentMessage> getLog() {
        return List.copyOf(log);
    }

    /**
     * Hands over the output lines recorded since the last call (deliveries and
     * skipped recipients, in order) and clears them, so each line is shown once.
     */
    public List<String> takeOutput() {
        List<String> lines = List.copyOf(outbox);
        outbox.clear();
        return lines;
    }

    /** The recipient of channel tests; not stored anywhere else in the system. */
    private static final class TestContact extends Person {
        TestContact() {
            super("TEST", "Test Recipient", "test@nonprofit.org", "+201000000099", ContactPreference.EMAIL);
        }
    }

    private static String subjectFor(SystemEventType type) {
        switch (type) {
            case DONATION_RECEIVED:
                return "Thank you for your donation";
            case VOLUNTEER_ASSIGNED:
                return "New volunteer assignment";
            case RESOURCE_DISTRIBUTED:
                return "Resources distributed";
            case URGENT_NEED:
                return "Urgent need";
            case EVENT_REGISTERED:
                return "Event registration";
            case EVENT_UPDATED:
                return "Event updated";
            case EVENT_REMINDER:
                return "Event reminder";
            case EVENT_CANCELLED:
                return "Event cancelled";
            default:
                return "Waitlist update";
        }
    }
}
