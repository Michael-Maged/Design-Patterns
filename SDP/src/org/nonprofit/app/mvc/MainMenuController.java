package org.nonprofit.app.mvc;

import org.nonprofit.beneficiary.mvc.BeneficiaryController;
import org.nonprofit.communication.mvc.CommunicationController;
import org.nonprofit.donation.mvc.DonationController;
import org.nonprofit.event.mvc.EventController;
import org.nonprofit.volunteer.mvc.VolunteerController;
import org.nonprofit.app.admin.AdminMenuController;
import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.app.singleton.DataStore;
import org.nonprofit.core.security.User;

/**
 * MVC pattern (controller): runs the main console menu. It takes the
 * user's choice from the {@link MainMenuView} and opens that module's own
 * MVC screen; each screen works on the shared service in the
 * {@link DataStore} Singleton and comes back here on "0. Back".
 * Option 6 opens the admin pages, but only for an admin: the check is
 * asked of the {@link NonProfitFacade} (FACADE pattern), not of the session directly.
 * A choice that is not on the menu is shown as a {@code !!} message and the
 * menu comes back; nothing the user types stops the program.
 */
public class MainMenuController {
    private final MainMenuView view;
    private final DonationController donationScreen;
    private final VolunteerController volunteerScreen;
    private final EventController eventScreen;
    private final BeneficiaryController beneficiaryScreen;
    private final CommunicationController communicationScreen;
    private final NonProfitFacade facade;
    private final AdminMenuController adminScreen;

    public MainMenuController(MainMenuView view, DonationController donationScreen,
            VolunteerController volunteerScreen, EventController eventScreen,
            BeneficiaryController beneficiaryScreen, CommunicationController communicationScreen,
            NonProfitFacade facade, AdminMenuController adminScreen) {
        if (view == null || donationScreen == null || volunteerScreen == null || eventScreen == null
                || beneficiaryScreen == null || communicationScreen == null || facade == null || adminScreen == null) {
            throw new IllegalArgumentException("The view, all five module screens, the facade and the admin screen are required");
        }
        this.facade = facade;
        this.adminScreen = adminScreen;
        this.view = view;
        this.donationScreen = donationScreen;
        this.volunteerScreen = volunteerScreen;
        this.eventScreen = eventScreen;
        this.beneficiaryScreen = beneficiaryScreen;
        this.communicationScreen = communicationScreen;
    }

    /** Shows the main menu again after every screen until the user chooses Exit. */
    public void run() {
        boolean running = true;
        while (running) {
            User user = facade.currentUser();
            String signedIn = user == null ? null : user.getFullName() + " (" + user.getRole() + ")";
            switch (view.showMainMenu(signedIn, facade.isAdmin())) {
                case 1: donationScreen.run(); break;
                case 2: volunteerScreen.run(); break;
                case 3: eventScreen.run(); break;
                case 4: beneficiaryScreen.run(); break;
                case 5: communicationScreen.run(); break;
                case 6: adminScreen.run(); break;
                case 0: running = false; break;
                default: view.showError("Please choose a number from the menu.");
            }
        }
        view.showMessage("Goodbye.");
    }
}
