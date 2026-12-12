package org.nonprofit.gui.admin;

import java.util.ArrayList;
import java.util.List;

import org.nonprofit.gui.common.Ui;

import javafx.scene.Node;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * The admin window: one tab per {@link AdminTab}. The main window opens it
 * only for an admin. A tab is refreshed each time it is selected, and the
 * selected tab is refreshed each time the admin window is opened.
 */
public class AdminPanel {
    private final VBox root;
    private final TabPane tabs = new TabPane();
    private final List<AdminTab> adminTabs;

    public AdminPanel(List<AdminTab> adminTabs) {
        this.adminTabs = new ArrayList<>(adminTabs);
        for (AdminTab adminTab : this.adminTabs) {
            Tab tab = new Tab(adminTab.title(), adminTab.content());
            tab.setClosable(false);
            tab.setId("admin-tab-" + adminTab.title().toLowerCase().replace(' ', '-'));
            tab.setOnSelectionChanged(e -> {
                if (tab.isSelected()) {
                    adminTab.refresh();
                }
            });
            tabs.getTabs().add(tab);
        }
        VBox.setVgrow(tabs, Priority.ALWAYS);
        root = new VBox(Ui.header("Admin", "Dashboard, user accounts and each module's admin tools. "
                + "Only users with the ADMIN role can open this page."), tabs);
        root.getStyleClass().add("screen");
    }

    /** Refreshes the tab that is showing. */
    public void refresh() {
        int selected = tabs.getSelectionModel().getSelectedIndex();
        if (selected >= 0) {
            adminTabs.get(selected).refresh();
        }
    }

    public Node getRoot() {
        return root;
    }
}
