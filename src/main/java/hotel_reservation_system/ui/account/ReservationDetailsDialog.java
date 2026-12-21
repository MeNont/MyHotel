package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JViewport;

import hotel_reservation_system.database.PaymentDAO;
import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.database.ServiceDAO;
import hotel_reservation_system.model.CatalogItem;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.model.PaymentSummary;
import hotel_reservation_system.model.ReservationRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class ReservationDetailsDialog {

    private ReservationDetailsDialog() {
    }

    static void show(Component parent, ReservationRow reservation, Runnable onChanged) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new ReservationDetailsCard(dialog, reservation, onChanged));
        StyledDialog.show(dialog, parent);
    }

    private static final class ReservationDetailsCard extends JPanel {

        private final JLabel infoLabel = StyledDialog.bodyLabel("");
        private final JLabel guestsLabel = StyledDialog.bodyLabel("Extra guests: none");
        private final JLabel paymentLabel = StyledDialog.bodyLabel("");
        private final JComboBox<String> statusBox = new JComboBox<>(new String[] {
                "pending", "confirmed", "checked_in", "checked_out", "cancelled"
        });
        private final JComboBox<String> paymentTypeBox = new JComboBox<>(new String[] {
                "cash", "credit_card", "bank_transfer"
        });
        private final JTextField amountField = StyledDialog.textField();
        private final JComboBox<CatalogItem> catalogBox = new JComboBox<>();
        private final JTextField quantityField = StyledDialog.textField();
        private ReservationRow reservation;
        private final Runnable onChanged;

        private ReservationDetailsCard(JDialog dialog, ReservationRow reservation, Runnable onChanged) {
            this.reservation = reservation;
            this.onChanged = onChanged;

            setOpaque(false);
            setLayout(new BorderLayout(0, 12));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));
            setDoubleBuffered(true);

            add(StyledDialog.header("Reservation Details", dialog::dispose), BorderLayout.NORTH);

            JPanel content = new JPanel();
            content.setOpaque(true);
            content.setBackground(Color.WHITE);
            content.setDoubleBuffered(true);
            content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

            content.add(infoLabel);
            content.add(Box.createRigidArea(new Dimension(0, 14)));

            statusBox.setAlignmentX(LEFT_ALIGNMENT);
            statusBox.setMaximumSize(new Dimension(StyledDialog.CONTENT_WIDTH, 36));
            content.add(StyledDialog.fieldLabel("Status"));
            content.add(Box.createRigidArea(new Dimension(0, 6)));
            content.add(statusBox);
            content.add(Box.createRigidArea(new Dimension(0, 8)));
            RoundedButton statusButton = new RoundedButton("Update Status");
            StyledDialog.sizeButton(statusButton);
            statusButton.addActionListener(e -> updateStatus());
            content.add(statusButton);
            content.add(Box.createRigidArea(new Dimension(0, 16)));

            content.add(guestsLabel);
            content.add(Box.createRigidArea(new Dimension(0, 8)));
            RoundedButton addGuestButton = new RoundedButton("Add Guest");
            StyledDialog.sizeButton(addGuestButton);
            addGuestButton.addActionListener(e -> AddGuestDialog.show(this, reservation.id(), this::refresh));
            content.add(addGuestButton);
            content.add(Box.createRigidArea(new Dimension(0, 16)));

            content.add(paymentLabel);
            content.add(Box.createRigidArea(new Dimension(0, 8)));
            content.add(paymentForm());
            content.add(Box.createRigidArea(new Dimension(0, 16)));
            content.add(serviceForm());

            JScrollPane scrollPane = new JScrollPane(content);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.setOpaque(true);
            scrollPane.setBackground(Color.WHITE);
            scrollPane.setDoubleBuffered(true);
            scrollPane.getViewport().setOpaque(true);
            scrollPane.getViewport().setBackground(Color.WHITE);
            scrollPane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setPreferredSize(new Dimension(StyledDialog.CONTENT_WIDTH + 24, 620));
            add(scrollPane, BorderLayout.CENTER);

            refresh();
        }

        private JPanel paymentForm() {
            JPanel form = new JPanel();
            form.setOpaque(true);
            form.setBackground(Color.WHITE);
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            form.setAlignmentX(LEFT_ALIGNMENT);

            paymentTypeBox.setAlignmentX(LEFT_ALIGNMENT);
            paymentTypeBox.setMaximumSize(new Dimension(StyledDialog.CONTENT_WIDTH, 36));
            form.add(StyledDialog.fieldLabel("Payment type"));
            form.add(Box.createRigidArea(new Dimension(0, 6)));
            form.add(paymentTypeBox);
            form.add(Box.createRigidArea(new Dimension(0, 8)));
            form.add(StyledDialog.fieldLabel("Amount"));
            form.add(Box.createRigidArea(new Dimension(0, 6)));
            form.add(amountField);
            form.add(Box.createRigidArea(new Dimension(0, 8)));

            RoundedButton addPaymentButton = new RoundedButton("Add Payment");
            StyledDialog.sizeButton(addPaymentButton);
            addPaymentButton.addActionListener(e -> addPayment());
            form.add(addPaymentButton);
            return form;
        }

        private JPanel serviceForm() {
            JPanel form = new JPanel();
            form.setOpaque(true);
            form.setBackground(Color.WHITE);
            form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
            form.setAlignmentX(LEFT_ALIGNMENT);

            catalogBox.setAlignmentX(LEFT_ALIGNMENT);
            catalogBox.setMaximumSize(new Dimension(StyledDialog.CONTENT_WIDTH, 36));
            quantityField.setText("1");
            form.add(StyledDialog.fieldLabel("Service"));
            form.add(Box.createRigidArea(new Dimension(0, 6)));
            form.add(catalogBox);
            form.add(Box.createRigidArea(new Dimension(0, 8)));
            form.add(StyledDialog.fieldLabel("Quantity"));
            form.add(Box.createRigidArea(new Dimension(0, 6)));
            form.add(quantityField);
            form.add(Box.createRigidArea(new Dimension(0, 8)));

            RoundedButton addServiceButton = new RoundedButton("Add Service");
            StyledDialog.sizeButton(addServiceButton);
            addServiceButton.addActionListener(e -> addService());
            form.add(addServiceButton);

            try {
                List<CatalogItem> items = ServiceDAO.catalog();
                for (CatalogItem item : items) {
                    catalogBox.addItem(item);
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Reservation Details", e.getMessage(), new Color(184, 72, 64));
            }
            return form;
        }

        private void refresh() {
            try {
                ReservationRow latest = ReservationDAO.findById(reservation.id());
                if (latest != null) {
                    reservation = latest;
                }

                infoLabel.setText("<html><body style='width:" + StyledDialog.CONTENT_WIDTH + "px'>"
                        + reservation.id() + " · " + reservation.guestName()
                        + "<br>Room " + reservation.roomNumber()
                        + " · " + reservation.checkIn() + " – " + reservation.checkOut()
                        + "<br>" + reservation.guestCount() + " guests · "
                        + reservation.price() + " TL · " + reservation.status()
                        + "</body></html>");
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
                    guestsLabel.setText("<html><body style='width:" + StyledDialog.CONTENT_WIDTH + "px'>"
                            + text + "</body></html>");
                }

                PaymentSummary summary = PaymentDAO.reservationSummary(reservation.id());
                paymentLabel.setText("<html><body style='width:" + StyledDialog.CONTENT_WIDTH + "px'>"
                        + "Room: " + summary.roomPrice()
                        + " · Services: " + summary.serviceTotal()
                        + "<br>Paid: " + summary.paid()
                        + " · Remaining: " + summary.remaining()
                        + "</body></html>");

                if (onChanged != null) {
                    onChanged.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Reservation Details", e.getMessage(), new Color(184, 72, 64));
            }
        }

        private void updateStatus() {
            try {
                ReservationDAO.changeStatus(reservation.id(), (String) statusBox.getSelectedItem());
                refresh();
            } catch (SQLException e) {
                AlertDialog.show(this, "Reservation Details", e.getMessage(), new Color(184, 72, 64));
            }
        }

        private void addPayment() {
            BigDecimal amount;
            try {
                amount = new BigDecimal(amountField.getText().trim());
            } catch (NumberFormatException e) {
                AlertDialog.show(this, "Reservation Details", "Amount must be a number.");
                return;
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                AlertDialog.show(this, "Reservation Details", "Amount must be greater than zero.");
                return;
            }

            try {
                PaymentDAO.addPayment(
                        reservation.id(),
                        null,
                        (String) paymentTypeBox.getSelectedItem(),
                        amount
                );
                amountField.setText("");
                refresh();
            } catch (SQLException e) {
                AlertDialog.show(this, "Reservation Details", e.getMessage(), new Color(184, 72, 64));
            }
        }

        private void addService() {
            CatalogItem item = (CatalogItem) catalogBox.getSelectedItem();
            if (item == null) {
                AlertDialog.show(this, "Reservation Details", "Select a catalog item.");
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(quantityField.getText().trim());
            } catch (NumberFormatException e) {
                AlertDialog.show(this, "Reservation Details", "Quantity must be a number.");
                return;
            }
            if (quantity <= 0) {
                AlertDialog.show(this, "Reservation Details", "Quantity must be greater than zero.");
                return;
            }

            try {
                ServiceDAO.addService(reservation.id(), item, quantity);
                refresh();
            } catch (SQLException e) {
                AlertDialog.show(this, "Reservation Details", e.getMessage(), new Color(184, 72, 64));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            StyledDialog.paintCard(this, g);
        }
    }
}
