package org.nonprofit.gui.donation;

import java.util.List;
import java.util.function.Supplier;

import org.nonprofit.donation.proxy.AuditEntry;
import org.nonprofit.gui.admin.AdminTab;
import org.nonprofit.gui.common.Dialogs;

import javafx.scene.Node;

/**
 * MVC pattern (controller) for the Donations admin tab.
 *
 * PROXY pattern in the GUI: shows the audit log kept by the donation
 * protection proxy: every call the screens made on the donation service,
 * who made it and whether the proxy allowed it or refused it ("Show denied
 * only" keeps the refused ones). The log is read-only here.
 *
 * It gets the log through the facade ({@code facade::donationAuditLog},
 * {@code facade::deniedDonationAttempts}), so it never holds the proxy itself.
 */
public class DonationAdminTab implements AdminTab {
    private final Supplier<List<AuditEntry>> auditLog;
    private final Supplier<List<AuditEntry>> deniedOnly;
    private final Dialogs dialogs;
    private final DonationAdminPanel panel = new DonationAdminPanel();

    /**
     * @param auditLog   every call, oldest first
     * @param deniedOnly only the refused calls, oldest first
     */
    public DonationAdminTab(Supplier<List<AuditEntry>> auditLog, Supplier<List<AuditEntry>> deniedOnly,
            Dialogs dialogs) {
        this.auditLog = auditLog;
        this.deniedOnly = deniedOnly;
        this.dialogs = dialogs;
        panel.onRefresh(this::refresh);
        panel.onDeniedOnly(this::refresh);
    }

    @Override
    public String title() {
        return "Donations";
    }

    @Override
    public Node content() {
        return panel.getRoot();
    }

    @Override
    public void refresh() {
        try {
            List<AuditEntry> all = auditLog.get();
            List<AuditEntry> denied = deniedOnly.get();
            panel.showLog(panel.isDeniedOnly() ? denied : all,
                    all.size() + " call(s), " + denied.size() + " denied");
            panel.showStatus(panel.isDeniedOnly() ? "Showing the denied attempts only." : "Showing every call.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            dialogs.error(e.getMessage());
        }
    }
}
