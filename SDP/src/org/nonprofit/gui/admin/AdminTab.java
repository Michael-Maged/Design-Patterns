package org.nonprofit.gui.admin;

import javafx.scene.Node;

/**
 * One tab of the admin window. Each module adds its own admin tab by
 * implementing this interface (usually in its {@code gui.<module>} package)
 * and adding one line to the ADMIN TABS block in
 * {@link org.nonprofit.gui.MainWindow}:
 *
 * <pre>
 * adminTabs.add(new DonationAdminTab(facade.donations(), dialogs));
 * </pre>
 *
 * The admin window never needs to know which tabs exist.
 */
public interface AdminTab {

    /** The text on the tab, e.g. "Donations". */
    String title();

    /** The tab's screen. Called once; keep the same node and update it in {@link #refresh()}. */
    Node content();

    /** Called every time the tab is opened, so it shows changes made elsewhere. */
    default void refresh() {
    }
}
