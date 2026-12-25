package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;

import hotel_reservation_system.database.PaymentDAO;
import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.model.PaymentSummary;
import hotel_reservation_system.model.ReservationRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;

public class ReservationDetailsPanel extends JPanel {

    private final JLabel titleLabel = new JLabel("Reservation Details");
    private final JLabel infoLabel = new JLabel(" ");
    private final JLabel guestsLabel = new JLabel("Extra guests: none");
    private final JLabel paymentLabel = new JLabel(" ");
    private final JComboBox<String> statusBox = new JComboBox<>(new String[] {
            "pending", "confirmed", "checked_in", "checked_out", "cancelled"
    });
    private final JTabbedPane tabs = new JTabbedPane();
    private final PaymentsPanel paymentsPanel = new PaymentsPanel(true);
    private final ServicesPanel servicesPanel = new ServicesPanel(true);
    private final Runnable onBack;
    private final Runnable onChanged;
    private ReservationRow reservation;

    public ReservationDetailsPanel(Runnable onBack, Runnable onChanged) {
        this.onBack = onBack;
        this.onChanged = onChanged;

        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        paymentsPanel.setOnChanged(this::refresh);
        servicesPanel.setOnChanged(this::refresh);

        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.addTab("Details", createDetailsTab());
        tabs.addTab("Payments", paymentsPanel);
        tabs.addTab("Services", servicesPanel);

        add(createHeader(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    public void showReservation(ReservationRow reservation) {
        this.reservation = reservation;
        tabs.setSelectedIndex(0);
        refresh();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        RoundedButton backButton = new RoundedButton("Back");
        backButton.addActionListener(e -> {
            if (onBack != null) {
                onBack.run();
            }
        });
        actions.add(backButton);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(actions, BorderLayout.EAST);
        return header;
    }

    private JPanel createDetailsTab() {
        JPanel tab = new JPanel();
        tab.setLayout(new BoxLayout(tab, BoxLayout.Y_AXIS));
        tab.setBackground(Color.WHITE);
        tab.setBorder(BorderFactory.createEmptyBorder(16, 4, 16, 4));

        styleLabel(infoLabel);
        styleLabel(guestsLabel);
        styleLabel(paymentLabel);
        statusBox.setMaximumSize(new Dimension(280, 36));
        statusBox.setAlignmentX(LEFT_ALIGNMENT);

        tab.add(infoLabel);
        tab.add(Box.createRigidArea(new Dimension(0, 16)));
        tab.add(fieldLabel("Status"));
        tab.add(Box.createRigidArea(new Dimension(0, 6)));
        tab.add(statusBox);
        tab.add(Box.createRigidArea(new Dimension(0, 8)));

        RoundedButton statusButton = new RoundedButton("Update Status");
        statusButton.setAlignmentX(LEFT_ALIGNMENT);
        statusButton.addActionListener(e -> updateStatus());
        tab.add(statusButton);
        tab.add(Box.createRigidArea(new Dimension(0, 18)));

        tab.add(guestsLabel);
        tab.add(Box.createRigidArea(new Dimension(0, 8)));
        RoundedButton addGuestButton = new RoundedButton("Add Guest");
        addGuestButton.setAlignmentX(LEFT_ALIGNMENT);
        addGuestButton.addActionListener(e -> {
            if (reservation != null) {
                AddGuestDialog.show(this, reservation.id(), this::refresh);
            }
        });
        tab.add(addGuestButton);
        tab.add(Box.createRigidArea(new Dimension(0, 18)));
        tab.add(paymentLabel);
        tab.add(Box.createVerticalGlue());
        return tab;
    }

    private void refresh() {
        if (reservation == null) {
            return;
        }

        try {
            ReservationRow latest = ReservationDAO.findById(reservation.id());
            if (latest != null) {
                reservation = latest;
            }

            titleLabel.setText("Reservation " + reservation.id());
            infoLabel.setText("<html>"
                    + reservation.guestName()
                    + "<br>Room " + reservation.roomNumber()
                    + " · " + reservation.checkIn() + " – " + reservation.checkOut()
                    + "<br>" + reservation.guestCount() + " guests · "
                    + reservation.price() + " TL · " + reservation.status()
                    + "</html>");
            statusBox.setSelectedItem(reservation.status());

            List<GuestModel> guests = ReservationDAO.extraGuests(reservation.id());
            if (guests.isEmpty()) {
                guestsLabel.setText("Extra guests: none");
            } else {
                StringBuilder text = new StringBuilder("Extra guests: ");
                for (int i = 0; i < guests.size(); i++) {
                    if (i > 0) {
                        text.append(", ");
                    }
                    text.append(guests.get(i).name()).append(" ").append(guests.get(i).surname());
                }
                guestsLabel.setText("<html>" + text + "</html>");
            }

            PaymentSummary summary = PaymentDAO.reservationSummary(reservation.id());
            paymentLabel.setText("<html>"
                    + "Room: " + summary.roomPrice()
                    + " · Services: " + summary.serviceTotal()
                    + "<br>Paid: " + summary.paid()
                    + " · Remaining: " + summary.remaining()
                    + "</html>");

            paymentsPanel.showReservation(reservation.id());
            servicesPanel.showReservation(reservation.id());

            if (onChanged != null) {
                onChanged.run();
            }
        } catch (SQLException e) {
            AlertDialog.show(this, "Reservation Details", e.getMessage(), new Color(184, 72, 64));
        }
    }

    private void updateStatus() {
        if (reservation == null) {
            return;
        }
        try {
            ReservationDAO.changeStatus(reservation.id(), (String) statusBox.getSelectedItem());
            refresh();
        } catch (SQLException e) {
            AlertDialog.show(this, "Reservation Details", e.getMessage(), new Color(184, 72, 64));
        }
    }

    private JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setAlignmentX(LEFT_ALIGNMENT);
        return label;
    }

    private void styleLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(new Color(55, 55, 55));
        label.setAlignmentX(LEFT_ALIGNMENT);
    }
}
