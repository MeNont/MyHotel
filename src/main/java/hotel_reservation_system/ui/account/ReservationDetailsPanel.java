package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.model.ReservationRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;

public class ReservationDetailsPanel extends JPanel {

    private final JLabel titleLabel = new JLabel("Reservation Details");
    private final JLabel infoLabel = new JLabel(" ");
    private final JLabel guestsLabel = new JLabel("Extra guests: none");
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

        JPanel sections = new JPanel(new GridBagLayout());
        sections.setOpaque(false);
        addSection(sections, createDetailsColumn(), 0, 0.20, 16);
        addSection(sections, wrapColumn(paymentsPanel), 1, 0.40, 16);
        addSection(sections, wrapColumn(servicesPanel), 2, 0.40, 0);

        add(createHeader(), BorderLayout.NORTH);
        add(sections, BorderLayout.CENTER);
    }

    public void showReservation(ReservationRow reservation) {
        this.reservation = reservation;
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

    private void addSection(JPanel sections, JPanel section, int column, double weight, int rightGap) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = column;
        constraints.gridy = 0;
        constraints.weightx = weight;
        constraints.weighty = 1;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.insets = new Insets(0, 0, 0, rightGap);
        sections.add(section, constraints);
    }

    private JPanel createDetailsColumn() {
        JPanel column = wrapColumn(null);
        column.setLayout(new BorderLayout(0, 12));

        JLabel title = new JLabel("Details");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        styleLabel(infoLabel);
        styleLabel(guestsLabel);
        content.add(infoLabel);
        content.add(Box.createRigidArea(new Dimension(0, 16)));
        content.add(guestsLabel);
        content.add(Box.createVerticalGlue());

        JPanel buttons = new JPanel();
        buttons.setOpaque(false);
        buttons.setLayout(new BoxLayout(buttons, BoxLayout.Y_AXIS));

        RoundedButton statusButton = new RoundedButton("Update Status");
        statusButton.setAlignmentX(LEFT_ALIGNMENT);
        statusButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        statusButton.addActionListener(e -> {
            if (reservation != null) {
                UpdateStatusDialog.show(this, reservation.id(), reservation.status(), this::refresh);
            }
        });

        RoundedButton addGuestButton = new RoundedButton("Add Guest");
        addGuestButton.setAlignmentX(LEFT_ALIGNMENT);
        addGuestButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        addGuestButton.addActionListener(e -> {
            if (reservation != null) {
                AddGuestDialog.show(this, reservation.id(), this::refresh);
            }
        });

        buttons.add(statusButton);
        buttons.add(Box.createRigidArea(new Dimension(0, 8)));
        buttons.add(addGuestButton);

        column.add(title, BorderLayout.NORTH);
        column.add(content, BorderLayout.CENTER);
        column.add(buttons, BorderLayout.SOUTH);
        return column;
    }

    private JPanel wrapColumn(JPanel inner) {
        JPanel column = new JPanel(new BorderLayout());
        column.setBackground(Color.WHITE);
        column.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230)),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));
        if (inner != null) {
            column.add(inner, BorderLayout.CENTER);
        }
        return column;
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
                    + "<br>" + reservation.checkIn() + " – " + reservation.checkOut()
                    + "<br>" + reservation.guestCount() + " guests"
                    + "<br>" + reservation.price() + " TL"
                    + "<br>" + reservation.status()
                    + "</html>");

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

            paymentsPanel.showReservation(reservation.id());
            servicesPanel.showReservation(reservation.id());

            if (onChanged != null) {
                onChanged.run();
            }
        } catch (SQLException e) {
            AlertDialog.show(this, "Reservation Details", e.getMessage(), new Color(184, 72, 64));
        }
    }

    private void styleLabel(JLabel label) {
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(new Color(55, 55, 55));
        label.setAlignmentX(LEFT_ALIGNMENT);
    }
}
