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
import javax.swing.JLabel;
import javax.swing.JPanel;

import hotel_reservation_system.database.RoomDAO;
import hotel_reservation_system.model.RoomStatusRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class RoomDetailsDialog {

    private RoomDetailsDialog() {
    }

    static void show(
            Component parent,
            RoomStatusRow room,
            Runnable onUpdated,
            Runnable onGoToReservation
    ) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new RoomDetailsCard(dialog, room, onUpdated, onGoToReservation));
        StyledDialog.show(dialog, parent);
    }

    private static final class RoomDetailsCard extends JPanel {

        private final JComboBox<String> statusBox = new JComboBox<>(new String[] {
                "available", "occupied", "dirty", "maintenance"
        });
        private RoomStatusRow room;

        private RoomDetailsCard(
                JDialog dialog,
                RoomStatusRow room,
                Runnable onUpdated,
                Runnable onGoToReservation
        ) {
            this.room = room;

            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            JLabel infoLabel = StyledDialog.bodyLabel("");
            StyledDialog.fitLabel(infoLabel);
            refreshInfo(infoLabel);

            add(StyledDialog.header("Room Details", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(infoLabel);
            add(Box.createRigidArea(new Dimension(0, 16)));

            StyledDialog.fitCombo(statusBox);
            statusBox.setSelectedItem(room.status());
            add(StyledDialog.fieldLabel("Status"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(statusBox);
            add(Box.createRigidArea(new Dimension(0, 12)));

            RoundedButton updateButton = new RoundedButton("Update Status");
            StyledDialog.sizeButton(updateButton);
            updateButton.addActionListener(e -> updateStatus(infoLabel, onUpdated));
            add(updateButton);
            add(Box.createRigidArea(new Dimension(0, 10)));

            RoundedButton reservationButton = new RoundedButton("Go to Reservation");
            StyledDialog.sizeButton(reservationButton);
            reservationButton.addActionListener(e -> {
                dialog.dispose();
                if (onGoToReservation != null) {
                    onGoToReservation.run();
                }
            });
            add(reservationButton);

            StyledDialog.lockCardWidth(this);
        }

        private void refreshInfo(JLabel infoLabel) {
            infoLabel.setText("<html><body style='width:" + (StyledDialog.CONTENT_WIDTH - 8) + "px'>"
                    + "Room " + room.number()
                    + "<br>Floor " + room.floor()
                    + " · " + room.categoryName()
                    + "<br>Type " + room.typeId()
                    + " · " + room.status()
                    + "</body></html>");
            StyledDialog.fitLabel(infoLabel);
        }

        private void updateStatus(JLabel infoLabel, Runnable onUpdated) {
            String status = (String) statusBox.getSelectedItem();
            try {
                RoomDAO.updateStatus(room.number(), status);
                room = new RoomStatusRow(
                        room.number(),
                        room.floor(),
                        room.typeId(),
                        room.categoryName(),
                        status
                );
                refreshInfo(infoLabel);
                if (onUpdated != null) {
                    onUpdated.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Room Details", e.getMessage(), new Color(184, 72, 64));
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
