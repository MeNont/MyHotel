package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import hotel_reservation_system.database.GuestDAO;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class GuestDetailsDialog {

    private GuestDetailsDialog() {
    }

    static void show(Component parent, GuestModel guest, Runnable onUpdated) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new GuestDetailsCard(dialog, guest, onUpdated));
        StyledDialog.show(dialog, parent);
    }

    private static final class GuestDetailsCard extends JPanel {

        private final JTextField phoneField = StyledDialog.textField();
        private final JTextField emailField = StyledDialog.textField();
        private final JLabel reservationsLabel = StyledDialog.bodyLabel("Reservations: ");

        private GuestDetailsCard(JDialog dialog, GuestModel guest, Runnable onUpdated) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            JLabel nameLabel = StyledDialog.bodyLabel(guest.name() + " " + guest.surname());
            JLabel nationalIdLabel = StyledDialog.bodyLabel("National ID: " + guest.nationalId());
            StyledDialog.fitLabel(nameLabel);
            StyledDialog.fitLabel(nationalIdLabel);
            StyledDialog.fitLabel(reservationsLabel);

            add(StyledDialog.header("Guest Details", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(nameLabel);
            add(Box.createRigidArea(new Dimension(0, 4)));
            add(nationalIdLabel);
            add(Box.createRigidArea(new Dimension(0, 16)));

            phoneField.setText(guest.phone() == null ? "" : guest.phone());
            emailField.setText(guest.email() == null ? "" : guest.email());
            add(StyledDialog.fieldLabel("Phone"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(phoneField);
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(StyledDialog.fieldLabel("Email"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(emailField);
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(reservationsLabel);
            add(Box.createRigidArea(new Dimension(0, 18)));

            RoundedButton updateButton = new RoundedButton("Update Contact");
            StyledDialog.sizeButton(updateButton);
            updateButton.addActionListener(e -> updateContact(dialog, guest.id(), onUpdated));
            add(updateButton);

            loadReservations(guest.id());
            StyledDialog.lockCardWidth(this);
        }

        private void loadReservations(String guestId) {
            try {
                List<String> ids = GuestDAO.reservationIds(guestId);
                if (ids.isEmpty()) {
                    reservationsLabel.setText("Reservations: none");
                } else {
                    reservationsLabel.setText("<html><body style='width:"
                            + (StyledDialog.CONTENT_WIDTH - 8)
                            + "px'>Reservations: "
                            + String.join(", ", ids)
                            + "</body></html>");
                }
                StyledDialog.fitLabel(reservationsLabel);
            } catch (SQLException e) {
                AlertDialog.show(this, "Guest Details", e.getMessage(), new Color(184, 72, 64));
            }
        }

        private void updateContact(JDialog dialog, String guestId, Runnable onUpdated) {
            if (phoneField.getText().isBlank()) {
                AlertDialog.show(this, "Guest Details", "Phone is required.");
                return;
            }

            try {
                GuestDAO.updateContact(guestId, phoneField.getText().trim(), emailField.getText().trim());
                dialog.dispose();
                if (onUpdated != null) {
                    onUpdated.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Guest Details", e.getMessage(), new Color(184, 72, 64));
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
}
