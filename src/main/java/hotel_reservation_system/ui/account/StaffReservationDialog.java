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
import javax.swing.DefaultListCellRenderer;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextField;

import hotel_reservation_system.database.GuestDAO;
import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.model.RoomModel;
import hotel_reservation_system.model.SearchCriteria;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

public final class StaffReservationDialog {

    private StaffReservationDialog() {
    }

    public static void show(Component parent, RoomModel room, SearchCriteria criteria, Runnable onReserved) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new StaffReservationCard(dialog, room, criteria, onReserved));
        StyledDialog.show(dialog, parent);
    }

    private static final class StaffReservationCard extends JPanel {

        private final JComboBox<String> guestTypeBox = new JComboBox<>(new String[] {
                "Existing guest", "New guest"
        });
        private final JComboBox<GuestModel> guestBox = new JComboBox<>();
        private final JPanel existingPanel = new JPanel();
        private final JPanel newPanel = new JPanel();
        private final JTextField nationalIdField = StyledDialog.textField();
        private final JTextField nameField = StyledDialog.textField();
        private final JTextField surnameField = StyledDialog.textField();
        private final JTextField phoneField = StyledDialog.textField();
        private final JTextField emailField = StyledDialog.textField();

        private StaffReservationCard(
                JDialog dialog,
                RoomModel room,
                SearchCriteria criteria,
                Runnable onReserved
        ) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            StyledDialog.fitCombo(guestTypeBox);
            StyledDialog.fitCombo(guestBox);
            guestBox.setRenderer(new GuestRenderer());

            add(StyledDialog.header("Reserve", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(StyledDialog.fieldLabel("Guest"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(guestTypeBox);
            add(Box.createRigidArea(new Dimension(0, 12)));

            existingPanel.setOpaque(false);
            existingPanel.setLayout(new BoxLayout(existingPanel, BoxLayout.Y_AXIS));
            existingPanel.setAlignmentX(LEFT_ALIGNMENT);
            existingPanel.add(StyledDialog.fieldLabel("Existing guest"));
            existingPanel.add(Box.createRigidArea(new Dimension(0, 6)));
            existingPanel.add(guestBox);

            newPanel.setOpaque(false);
            newPanel.setLayout(new BoxLayout(newPanel, BoxLayout.Y_AXIS));
            newPanel.setAlignmentX(LEFT_ALIGNMENT);
            addField(newPanel, "National ID", nationalIdField);
            addField(newPanel, "Name", nameField);
            addField(newPanel, "Surname", surnameField);
            addField(newPanel, "Phone", phoneField);
            addField(newPanel, "Email", emailField);

            add(existingPanel);
            add(newPanel);
            add(Box.createRigidArea(new Dimension(0, 8)));

            RoundedButton reserveButton = new RoundedButton("Reserve");
            StyledDialog.sizeButton(reserveButton);
            reserveButton.addActionListener(e -> submit(dialog, room, criteria, onReserved));
            add(reserveButton);

            guestTypeBox.addActionListener(e -> showGuestMode());
            loadGuests();
            showGuestMode();
            StyledDialog.lockCardWidth(this);
        }

        private void addField(JPanel panel, String label, JTextField field) {
            panel.add(StyledDialog.fieldLabel(label));
            panel.add(Box.createRigidArea(new Dimension(0, 6)));
            panel.add(field);
            panel.add(Box.createRigidArea(new Dimension(0, 12)));
        }

        private void loadGuests() {
            try {
                List<GuestModel> guests = GuestDAO.search("");
                for (GuestModel guest : guests) {
                    guestBox.addItem(guest);
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Reserve", e.getMessage(), new Color(184, 72, 64));
            }
        }

        private void showGuestMode() {
            boolean existing = "Existing guest".equals(guestTypeBox.getSelectedItem());
            existingPanel.setVisible(existing);
            newPanel.setVisible(!existing);
            revalidate();
            repaint();
            JDialog dialog = (JDialog) javax.swing.SwingUtilities.getWindowAncestor(this);
            if (dialog != null) {
                dialog.pack();
            }
        }

        private void submit(JDialog dialog, RoomModel room, SearchCriteria criteria, Runnable onReserved) {
            String nationalId;
            String name;
            String surname;
            String phone;
            String email;

            if ("Existing guest".equals(guestTypeBox.getSelectedItem())) {
                GuestModel guest = (GuestModel) guestBox.getSelectedItem();
                if (guest == null) {
                    AlertDialog.show(this, "Reserve", "Select an existing guest.");
                    return;
                }
                nationalId = guest.nationalId();
                name = guest.name();
                surname = guest.surname();
                phone = guest.phone();
                email = guest.email() == null ? "" : guest.email();
            } else {
                nationalId = nationalIdField.getText().trim();
                name = nameField.getText().trim();
                surname = surnameField.getText().trim();
                phone = phoneField.getText().trim();
                email = emailField.getText().trim();
                if (nationalId.isBlank() || name.isBlank() || surname.isBlank() || phone.isBlank()) {
                    AlertDialog.show(this, "Reserve", "Please fill in national ID, name, surname and phone.");
                    return;
                }
            }

            try {
                String reservationId = ReservationDAO.createBooking(
                        room.type_id(),
                        criteria.checkIn(),
                        criteria.checkOut(),
                        criteria.guestCount(),
                        nationalId,
                        name,
                        surname,
                        phone,
                        email
                );
                java.awt.Window owner = dialog.getOwner();
                dialog.dispose();
                AlertDialog.show(owner, "Reservation Created", "Reservation ID: " + reservationId);
                if (onReserved != null) {
                    onReserved.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Reservation Failed", e.getMessage(), new Color(184, 72, 64));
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

    private static final class GuestRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(
                JList<?> list,
                Object value,
                int index,
                boolean isSelected,
                boolean cellHasFocus
        ) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof GuestModel guest) {
                setText(guest.name() + " " + guest.surname() + " · " + guest.nationalId());
            }
            return this;
        }
    }
}
