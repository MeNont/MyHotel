package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.ScrollPaneConstants;

import hotel_reservation_system.database.PaymentDAO;
import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.model.PaymentSummary;
import hotel_reservation_system.model.ReservationRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class ReservationDetailsDialog {

    private ReservationDetailsDialog() {
    }

    static void show(
            Component parent,
            ReservationRow reservation,
            Runnable onChanged,
            Consumer<String> onListPayments,
            Consumer<String> onListServices
    ) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new ReservationDetailsCard(
                dialog, reservation, onChanged, onListPayments, onListServices
        ));
        StyledDialog.show(dialog, parent);
    }

    private static final class ReservationDetailsCard extends JPanel {

        private final JLabel infoLabel = StyledDialog.bodyLabel("");
        private final JLabel guestsLabel = StyledDialog.bodyLabel("Extra guests: none");
        private final JLabel paymentLabel = StyledDialog.bodyLabel("");
        private final JComboBox<String> statusBox = new JComboBox<>(new String[] {
                "pending", "confirmed", "checked_in", "checked_out", "cancelled"
        });
        private ReservationRow reservation;
        private final Runnable onChanged;
        private final Consumer<String> onListPayments;
        private final Consumer<String> onListServices;
        private final JDialog dialog;

        private ReservationDetailsCard(
                JDialog dialog,
                ReservationRow reservation,
                Runnable onChanged,
                Consumer<String> onListPayments,
                Consumer<String> onListServices
        ) {
            this.dialog = dialog;
            this.reservation = reservation;
            this.onChanged = onChanged;
            this.onListPayments = onListPayments;
            this.onListServices = onListServices;

            setOpaque(false);
            setLayout(new BorderLayout(0, 12));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));
            setDoubleBuffered(true);

            add(StyledDialog.header("Reservation Details", dialog::dispose), BorderLayout.NORTH);

            ScrollContent content = new ScrollContent();
            content.add(infoLabel);
            content.add(Box.createRigidArea(new Dimension(0, 14)));

            StyledDialog.fitCombo(statusBox);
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

            RoundedButton addPaymentButton = new RoundedButton("Add Payment");
            StyledDialog.sizeButton(addPaymentButton);
            addPaymentButton.addActionListener(e -> AddPaymentDialog.show(this, reservation.id(), this::refresh));
            content.add(addPaymentButton);
            content.add(Box.createRigidArea(new Dimension(0, 8)));

            RoundedButton listPaymentsButton = new RoundedButton("List Payments");
            StyledDialog.sizeButton(listPaymentsButton);
            listPaymentsButton.addActionListener(e -> listPayments());
            content.add(listPaymentsButton);
            content.add(Box.createRigidArea(new Dimension(0, 16)));

            RoundedButton addServiceButton = new RoundedButton("Add Service");
            StyledDialog.sizeButton(addServiceButton);
            addServiceButton.addActionListener(e -> AddServiceDialog.show(this, reservation.id(), this::refresh));
            content.add(addServiceButton);
            content.add(Box.createRigidArea(new Dimension(0, 8)));

            RoundedButton listServicesButton = new RoundedButton("List Services");
            StyledDialog.sizeButton(listServicesButton);
            listServicesButton.addActionListener(e -> listServices());
            content.add(listServicesButton);

            JScrollPane scrollPane = new JScrollPane(content);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.setOpaque(true);
            scrollPane.setBackground(Color.WHITE);
            scrollPane.setDoubleBuffered(true);
            scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.getViewport().setOpaque(true);
            scrollPane.getViewport().setBackground(Color.WHITE);
            scrollPane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setPreferredSize(new Dimension(StyledDialog.CONTENT_WIDTH, 520));
            add(scrollPane, BorderLayout.CENTER);

            refresh();
            StyledDialog.lockCardWidth(this);
        }

        private void refresh() {
            try {
                ReservationRow latest = ReservationDAO.findById(reservation.id());
                if (latest != null) {
                    reservation = latest;
                }

                infoLabel.setText("<html><body style='width:" + (StyledDialog.CONTENT_WIDTH - 8) + "px'>"
                        + reservation.id() + " · " + reservation.guestName()
                        + "<br>Room " + reservation.roomNumber()
                        + " · " + reservation.checkIn() + " – " + reservation.checkOut()
                        + "<br>" + reservation.guestCount() + " guests · "
                        + reservation.price() + " TL · " + reservation.status()
                        + "</body></html>");
                StyledDialog.fitLabel(infoLabel);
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
                    guestsLabel.setText("<html><body style='width:" + (StyledDialog.CONTENT_WIDTH - 8) + "px'>"
                            + text + "</body></html>");
                }
                StyledDialog.fitLabel(guestsLabel);

                PaymentSummary summary = PaymentDAO.reservationSummary(reservation.id());
                paymentLabel.setText("<html><body style='width:" + (StyledDialog.CONTENT_WIDTH - 8) + "px'>"
                        + "Room: " + summary.roomPrice()
                        + " · Services: " + summary.serviceTotal()
                        + "<br>Paid: " + summary.paid()
                        + " · Remaining: " + summary.remaining()
                        + "</body></html>");
                StyledDialog.fitLabel(paymentLabel);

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

        private void listPayments() {
            dialog.dispose();
            if (onListPayments != null) {
                onListPayments.accept(reservation.id());
            }
        }

        private void listServices() {
            dialog.dispose();
            if (onListServices != null) {
                onListServices.accept(reservation.id());
            }
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            size.width = StyledDialog.cardWidth();
            return size;
        }

        @Override
        protected void paintComponent(Graphics g) {
            StyledDialog.paintCard(this, g);
        }
    }

    private static final class ScrollContent extends JPanel implements Scrollable {

        private ScrollContent() {
            setOpaque(true);
            setBackground(Color.WHITE);
            setDoubleBuffered(true);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 80;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
