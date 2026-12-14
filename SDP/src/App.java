import java.io.PrintStream;
import java.util.Scanner;

import org.nonprofit.app.SampleData;
import org.nonprofit.app.SystemDemo;
import org.nonprofit.app.admin.AdminMenuController;
import org.nonprofit.app.admin.AdminMenuView;
import org.nonprofit.app.admin.LoginController;
import org.nonprofit.app.admin.LoginView;
import org.nonprofit.app.facade.NonProfitFacade;
import org.nonprofit.app.mvc.MainMenuController;
import org.nonprofit.app.mvc.MainMenuView;
import org.nonprofit.app.singleton.DataStore;
import org.nonprofit.beneficiary.mvc.BeneficiaryController;
import org.nonprofit.beneficiary.mvc.BeneficiaryView;
import org.nonprofit.communication.mvc.CommunicationController;
import org.nonprofit.communication.mvc.CommunicationView;
import org.nonprofit.donation.mvc.DonationController;
import org.nonprofit.donation.mvc.DonationView;
import org.nonprofit.event.mvc.EventController;
import org.nonprofit.event.mvc.EventView;
import org.nonprofit.event.observer.Attendee;
import org.nonprofit.volunteer.mvc.VolunteerController;
import org.nonprofit.volunteer.mvc.VolunteerView;

/**
 * Starts the non-profit management system.
 * <ul>
 *   <li>{@code java -cp bin App} loads sample data, asks the user to sign in and opens the
 *       console menu (MVC: MainMenuView and MainMenuController, which open the five module
 *       screens and, for an admin, the admin pages).</li>
 *   <li>{@code java -cp bin App --demo} runs the scripted walkthrough of every module and pattern.</li>
 * </ul>
 * Everything is reached through the {@link NonProfitFacade} (FACADE pattern), which sits on the
 * {@link DataStore} Singleton.
 */
public class App {

    public static void main(String[] args) {
        DataStore store = DataStore.getInstance();
        if (args.length > 0 && args[0].equals("--demo")) {
            SystemDemo.run(store);
            return;
        }

        NonProfitFacade facade = new NonProfitFacade(store);
        PrintStream console = System.out;

        // The sample data sends its own thank-yous and notices; keep them off the screen
        // by taking and dropping the messages it sent and the attendees' notes.
        SampleData.load(store);
        facade.takeDeliveries();
        for (Attendee attendee : facade.events().listAttendees()) {
            attendee.takeNewNotes();
        }
        console.println(">> Sample data loaded: " + facade.donations().getDonors().size() + " donors, "
                + facade.volunteers().listVolunteers().size() + " volunteers, "
                + facade.events().listEvents().size() + " events, "
                + facade.beneficiaries().listBeneficiaries().size() + " beneficiaries.");

        // One Scanner for all screens, so none swallows another's input.
        Scanner in = new Scanner(System.in);
        if (new LoginController(facade, new LoginView(in, console), SampleData.LOGIN_HINT).run() == null) {
            console.println(">> Goodbye.");
            return;
        }

        // The module screens are made after the sample data, so their notifications start now.
        // Each screen shows what Communication sent after every action; the Communication
        // screen reaches the other modules' people only through the facade's look-ups.
        DonationController donationScreen = new DonationController(
                facade.donations(), new DonationView(in), true, facade::takeDeliveries);
        VolunteerController volunteerScreen = new VolunteerController(
                facade.volunteers(), new VolunteerView(in, console), true, facade::takeDeliveries);
        EventController eventScreen = new EventController(
                facade.events(), new EventView(in, console), true, facade::takeDeliveries);
        BeneficiaryController beneficiaryScreen = new BeneficiaryController(
                facade.beneficiaries(), facade.beneficiaryHistory(), new BeneficiaryView(in, console), true,
                facade::takeDeliveries);
        CommunicationController communicationScreen = new CommunicationController(
                facade.communication(), new CommunicationView(in, console), true,
                facade::membersOf, facade::findPerson, facade::eventAudience);
        AdminMenuController adminScreen = new AdminMenuController(facade, new AdminMenuView(in, console));
        new MainMenuController(new MainMenuView(in, console), donationScreen, volunteerScreen,
                eventScreen, beneficiaryScreen, communicationScreen, facade, adminScreen).run();
        facade.logout();
    }
}
