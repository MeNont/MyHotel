package hotel_reservation_system.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import hotel_reservation_system.ui.account.EventsPanel;
import hotel_reservation_system.ui.account.GuestsPanel;
import hotel_reservation_system.ui.account.ManagementPanel;
import hotel_reservation_system.ui.account.PaymentsPanel;
import hotel_reservation_system.ui.account.ReservationsPanel;
import hotel_reservation_system.ui.account.RoomStatusPanel;
import hotel_reservation_system.ui.account.ServicesPanel;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.util.UITheme;

public class AccountFrame extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel pages = new JPanel(cardLayout);
    private final PaymentsPanel paymentsPanel = new PaymentsPanel();
    private final ServicesPanel servicesPanel = new ServicesPanel();
    private final ReservationsPanel reservationsPanel;
    private final RoomStatusPanel roomStatusPanel;

    public AccountFrame(String role) {
        setTitle("Hotel Reservation System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 752));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(Color.WHITE);
        setLayout(new BorderLayout());

        reservationsPanel = new ReservationsPanel(this::openReservationPayments, this::openReservationServices);
        roomStatusPanel = new RoomStatusPanel(this::openRoomReservation);

        pages.setBackground(Color.WHITE);
        pages.add(reservationsPanel, "Reservations");
        pages.add(roomStatusPanel, "Room Status");
        pages.add(new GuestsPanel(), "Guests");
        pages.add(servicesPanel, "Services");
        pages.add(paymentsPanel, "Payments");
        pages.add(new EventsPanel(), "Events");

        boolean managerOrAdmin = "manager".equals(role) || "admin".equals(role);
        if (managerOrAdmin) {
            pages.add(new ManagementPanel(role), "Management");
        }

        add(createSidebar(role, managerOrAdmin), BorderLayout.WEST);
        add(pages, BorderLayout.CENTER);
        cardLayout.show(pages, "Reservations");
    }

    private JPanel createSidebar(String role, boolean managerOrAdmin) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(Color.WHITE);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(24, 16, 24, 16)
        ));

        JLabel title = new JLabel("Account");
        title.setFont(UITheme.BOLD_FONT);
        title.setForeground(new Color(30, 30, 30));
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel roleLabel = new JLabel(role == null ? "" : role);
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        roleLabel.setForeground(new Color(90, 96, 102));
        roleLabel.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(Box.createRigidArea(new Dimension(0, 6)));
        sidebar.add(roleLabel);
        sidebar.add(Box.createRigidArea(new Dimension(0, 24)));

        addPageButton(sidebar, "Reservations");
        addPageButton(sidebar, "Room Status");
        addPageButton(sidebar, "Guests");
        addPageButton(sidebar, "Services");
        addPageButton(sidebar, "Payments");
        addPageButton(sidebar, "Events");
        if (managerOrAdmin) {
            addPageButton(sidebar, "Management");
        }

        sidebar.add(Box.createVerticalGlue());

        RoundedButton logoutButton = new RoundedButton("Log out");
        stretchSidebarButton(logoutButton);
        logoutButton.addActionListener(e -> logout());
        sidebar.add(logoutButton);

        return sidebar;
    }

    private void addPageButton(JPanel sidebar, String pageName) {
        RoundedButton button = new RoundedButton(pageName);
        stretchSidebarButton(button);
        button.addActionListener(e -> showPage(pageName));
        sidebar.add(button);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
    }

    private void stretchSidebarButton(RoundedButton button) {
        button.setAlignmentX(LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        button.setPreferredSize(new Dimension(188, 44));
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    private void showPage(String pageName) {
        if ("Reservations".equals(pageName)) {
            reservationsPanel.reload();
        } else if ("Room Status".equals(pageName)) {
            roomStatusPanel.reload();
        }
        cardLayout.show(pages, pageName);
    }

    private void openRoomReservation(String roomNumber) {
        cardLayout.show(pages, "Reservations");
        reservationsPanel.openCurrentForRoom(roomNumber);
    }

    private void openReservationPayments(String reservationId) {
        cardLayout.show(pages, "Payments");
        paymentsPanel.showReservation(reservationId);
    }

    private void openReservationServices(String reservationId) {
        cardLayout.show(pages, "Services");
        servicesPanel.showReservation(reservationId);
    }

    private void logout() {
        dispose();
        MainFrame mainFrame = new MainFrame();
        mainFrame.setVisible(true);
    }
}
