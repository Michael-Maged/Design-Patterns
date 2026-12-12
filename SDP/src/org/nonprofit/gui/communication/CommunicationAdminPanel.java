package org.nonprofit.gui.communication;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import org.nonprofit.communication.model.SentMessage;
import org.nonprofit.core.model.ContactPreference;
import org.nonprofit.gui.common.Ui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * MVC pattern (view): the Communication admin tab. A channel picker with a
 * "Test channel" button and the text the provider delivered, then the
 * provider log. It never calls a service; {@link CommunicationAdminTab}
 * (the controller) tells it what to show.
 */
public class CommunicationAdminPanel {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ComboBox<ContactPreference> channel = new ComboBox<>();
    private final Button test = Ui.button("Test channel", "comm-admin-test");
    private final TextArea delivered = new TextArea();
    private final TableView<SentMessage> log = Ui.table("comm-admin-log", "No messages sent yet");
    private final Label counts = new Label();
    private final Label status = Ui.statusBar("comm-admin-status");
    private final VBox root;

    /** @param label the provider behind each channel, e.g. EMAIL to "Email (SendGrid)" */
    public CommunicationAdminPanel(List<ContactPreference> channels, Function<ContactPreference, String> label) {
        channel.setId("comm-admin-channel");
        channel.getItems().setAll(channels);
        channel.getSelectionModel().selectFirst();
        channel.setConverter(new StringConverter<>() {
            @Override
            public String toString(ContactPreference value) {
                return value == null ? "" : label.apply(value);
            }

            @Override
            public ContactPreference fromString(String text) {
                return null;
            }
        });

        delivered.setId("comm-admin-delivered");
        delivered.setEditable(false);
        delivered.setWrapText(true);
        delivered.setPrefRowCount(5);
        delivered.getStyleClass().add("mono");
        delivered.setPromptText("Pick a channel and press Test channel: the provider's delivery shows here.");

        log.getColumns().add(Ui.column("Time", 150, (SentMessage m) -> TIME.format(m.getTime())));
        log.getColumns().add(Ui.column("Channel (provider)", 160, SentMessage::getChannel));
        log.getColumns().add(Ui.column("Recipient", 160, SentMessage::getRecipient));
        log.getColumns().add(Ui.column("Subject", 240, SentMessage::getSubject));
        counts.setId("comm-admin-counts");
        counts.getStyleClass().add("muted");

        Node testSection = Ui.section("Test a channel", Ui.toolbar(channel, test), delivered);
        Node logSection = Ui.section("Provider log", Ui.toolbar(counts), log);
        VBox.setVgrow(logSection, Priority.ALWAYS);
        root = new VBox(10, testSection, logSection, status);
        root.setStyle("-fx-padding: 12 0 0 0;");
    }

    public void onTest(Runnable action) {
        test.setOnAction(e -> action.run());
    }

    /** @return the channel picked, or null */
    public ContactPreference selectedChannel() {
        return channel.getValue();
    }

    public void showDelivered(String text) {
        delivered.setText(text);
    }

    /** The newest message first. */
    public void showLog(List<SentMessage> messages, String providerCounts) {
        List<SentMessage> newestFirst = new ArrayList<>(messages);
        Collections.reverse(newestFirst);
        log.getItems().setAll(newestFirst);
        counts.setText(providerCounts);
    }

    public void showStatus(String text) {
        status.setText(text);
    }

    public Node getRoot() {
        return root;
    }
}
