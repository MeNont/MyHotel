package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Window;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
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

        private final JDialog dialog;
        private final JComboBox<String> guestTypeBox = new JComboBox<>(new String[] {
                "Existing guest", "New guest"
        });
        private final JPanel existingPanel = new JPanel();
        private final JPanel newPanel = new JPanel();
        private final JTextField searchNationalIdField = StyledDialog.textField();
        private final JLabel searchResultLabel = StyledDialog.bodyLabel("Search by national ID.");
        private final JTextField nationalIdField = StyledDialog.textField();
        private final JTextField nameField = StyledDialog.textField();
        private final JTextField surnameField = StyledDialog.textField();
        private final JTextField phoneField = StyledDialog.textField();
        private final JTextField emailField = StyledDialog.textField();
        private GuestModel foundGuest;

        private StaffReservationCard(
                JDialog dialog,
                RoomModel room,
                SearchCriteria criteria,
                Runnable onReserved
        ) {
            this.dialog = dialog;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            StyledDialog.fitCombo(guestTypeBox);

            add(StyledDialog.header("Reserve", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(StyledDialog.fieldLabel("Guest"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(guestTypeBox);
            add(Box.createRigidArea(new Dimension(0, 12)));

            existingPanel.setOpaque(false);
            existingPanel.setLayout(new BoxLayout(existingPanel, BoxLayout.Y_AXIS));
            existingPanel.setAlignmentX(LEFT_ALIGNMENT);
            existingPanel.add(StyledDialog.fieldLabel("National ID"));
            existingPanel.add(Box.createRigidArea(new Dimension(0, 6)));
            existingPanel.add(searchNationalIdField);
            existingPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            RoundedButton searchButton = new RoundedButton("Search");
            StyledDialog.sizeButton(searchButton);
            searchButton.addActionListener(e -> searchGuest());
            existingPanel.add(searchButton);
            existingPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            StyledDialog.fitLabel(searchResultLabel);
            existingPanel.add(searchResultLabel);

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
            reserveButton.addActionListener(e -> submit(room, criteria, onReserved));
            add(reserveButton);

            guestTypeBox.addActionListener(e -> showGuestMode());
            searchNationalIdField.addActionListener(e -> searchGuest());
            showGuestMode();
        }

        private void addField(JPanel panel, String label, JTextField field) {
            panel.add(StyledDialog.fieldLabel(label));
            panel.add(Box.createRigidArea(new Dimension(0, 6)));
            panel.add(field);
            panel.add(Box.createRigidArea(new Dimension(0, 12)));
        }

        private void showGuestMode() {
            boolean existing = "Existing guest".equals(guestTypeBox.getSelectedItem());
            existingPanel.setVisible(existing);
            newPanel.setVisible(!existing);
            resizeDialog();
        }

        private void searchGuest() {
            String nationalId = searchNationalIdField.getText().trim();
            foundGuest = null;
            if (nationalId.isEmpty()) {
                showSearchResult("Enter a national ID.", true);
                return;
            }

            try {
                foundGuest = GuestDAO.findByNationalId(nationalId);
                if (foundGuest == null) {
                    showSearchResult("No guest found for this national ID.", true);
                } else {
                    showSearchResult(
                            foundGuest.name() + " " + foundGuest.surname()
                                    + "<br>" + foundGuest.phone()
                                    + "<br>" + (foundGuest.email() == null ? "" : foundGuest.email()),
                            false
                    );
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Reserve", e.getMessage(), new Color(184, 72, 64));
            }
        }

        private void showSearchResult(String text, boolean warning) {
            searchResultLabel.setText("<html><body style='width:" + (StyledDialog.CONTENT_WIDTH - 8) + "px'>"
                    + text + "</body></html>");
            searchResultLabel.setForeground(warning ? new Color(184, 72, 64) : new Color(35, 145, 95));
            StyledDialog.fitLabel(searchResultLabel);
            resizeDialog();
        }

        private void resizeDialog() {
            setPreferredSize(null);
            revalidate();
            repaint();
            if (dialog.isDisplayable()) {
                dialog.pack();
                dialog.setLocationRelativeTo(dialog.getOwner() != null ? dialog.getOwner() : dialog);
            }
        }

        private void submit(RoomModel room, SearchCriteria criteria, Runnable onReserved) {
            String nationalId;
            String name;
            String surname;
            String phone;
            String email;

            if ("Existing guest".equals(guestTypeBox.getSelectedItem())) {
                if (foundGuest == null) {
                    AlertDialog.show(this, "Reserve", "Search and select a matching guest first.");
                    return;
                }
                nationalId = foundGuest.nationalId();
                name = foundGuest.name();
                surname = foundGuest.surname();
                phone = foundGuest.phone();
                email = foundGuest.email() == null ? "" : foundGuest.email();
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
                Window owner = dialog.getOwner();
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
}
