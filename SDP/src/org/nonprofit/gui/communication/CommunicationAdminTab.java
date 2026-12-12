package org.nonprofit.gui.communication;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.nonprofit.communication.model.CommunicationService;
import org.nonprofit.communication.model.SentMessage;
import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.gui.admin.AdminTab;
import org.nonprofit.gui.common.Dialogs;

import javafx.scene.Node;

/**
 * MVC pattern (controller) for the Communication admin tab.
 *
 * ADAPTER pattern in the GUI: "Test channel" sends a sample message through
 * the provider behind the chosen channel (SendGrid, Twilio or Facebook) and
 * shows what it delivered; the provider log shows which provider sent every
 * message. The tab only ever sees {@link CommunicationService}; it does not
 * know an adapter or a third-party client exists.
 */
public class CommunicationAdminTab implements AdminTab {
    private final CommunicationService service;
    private final Dialogs dialogs;
    private final CommunicationAdminPanel panel;

    public CommunicationAdminTab(CommunicationService service, Dialogs dialogs) {
        this.service = service;
        this.dialogs = dialogs;
        this.panel = new CommunicationAdminPanel(List.of(ContactPreference.values()), service::channelNameFor);
        panel.onTest(this::test);
    }

    @Override
    public String title() {
        return "Communication";
    }

    @Override
    public Node content() {
        return panel.getRoot();
    }

    @Override
    public void refresh() {
        List<SentMessage> log = service.getLog();
        panel.showLog(log, providerCounts(log));
    }

    private void test() {
        ContactPreference channel = panel.selectedChannel();
        try {
            boolean sent = service.testChannel(channel);
            // The service keeps what it delivered (or why it skipped); show it here, not in the feed.
            panel.showDelivered(String.join("\n", service.takeOutput()).stripIndent());
            panel.showStatus(sent
                    ? "Test sent through " + service.channelNameFor(channel) + "."
                    : "The test message was not sent: see the text above.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            dialogs.error(e.getMessage());
        }
        refresh();
    }

    /** e.g. "Email (SendGrid): 3   SMS (Twilio): 5   Social (Facebook): 2". */
    private static String providerCounts(List<SentMessage> log) {
        if (log.isEmpty()) {
            return "No messages sent yet.";
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (SentMessage message : log) {
            counts.merge(message.getChannel(), 1, Integer::sum);
        }
        return counts.entrySet().stream()
                .map(entry -> entry.getKey() + ": " + entry.getValue())
                .collect(Collectors.joining("   "));
    }
}
