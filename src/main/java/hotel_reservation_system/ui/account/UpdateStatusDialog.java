package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;

import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class UpdateStatusDialog {

    private UpdateStatusDialog() {
    }

    static void show(Component parent, String reservationId, String currentStatus, Runnable onUpdated) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new UpdateStatusCard(dialog, reservationId, currentStatus, onUpdated));
        StyledDialog.show(dialog, parent);
    }

    private static final class UpdateStatusCard extends JPanel {

        private final JComboBox<String> statusBox = new JComboBox<>(new String[] {
                "pending", "confirmed", "checked_in", "checked_out", "cancelled"
        });

        private UpdateStatusCard(JDialog dialog, String reservationId, String currentStatus, Runnable onUpdated) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            StyledDialog.fitCombo(statusBox);
            statusBox.setSelectedItem(currentStatus);

            add(StyledDialog.header("Update Status", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(StyledDialog.fieldLabel("Status"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(statusBox);
            add(Box.createRigidArea(new Dimension(0, 16)));

            RoundedButton updateButton = new RoundedButton("Update Status");
            StyledDialog.sizeButton(updateButton);
            updateButton.addActionListener(e -> submit(dialog, reservationId, onUpdated));
            add(updateButton);

            StyledDialog.lockCardWidth(this);
        }

        private void submit(JDialog dialog, String reservationId, Runnable onUpdated) {
            try {
                ReservationDAO.changeStatus(reservationId, (String) statusBox.getSelectedItem());
                dialog.dispose();
                if (onUpdated != null) {
                    onUpdated.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Update Status", e.getMessage(), new Color(184, 72, 64));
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
