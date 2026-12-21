package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class AddGuestDialog {

    private AddGuestDialog() {
    }

    static void show(Component parent, String reservationId, Runnable onAdded) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new AddGuestCard(dialog, reservationId, onAdded));
        StyledDialog.show(dialog, parent);
    }

    private static final class AddGuestCard extends JPanel {

        private final JTextField nationalIdField = StyledDialog.textField();
        private final JTextField nameField = StyledDialog.textField();
        private final JTextField surnameField = StyledDialog.textField();
        private final JTextField phoneField = StyledDialog.textField();
        private final JTextField emailField = StyledDialog.textField();

        private AddGuestCard(JDialog dialog, String reservationId, Runnable onAdded) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            add(StyledDialog.header("Add Guest", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 16)));
            addField("National ID", nationalIdField);
            addField("Name", nameField);
            addField("Surname", surnameField);
            addField("Phone", phoneField);
            addField("Email", emailField);

            RoundedButton addButton = new RoundedButton("Add Guest");
            StyledDialog.sizeButton(addButton);
            addButton.addActionListener(e -> submit(dialog, reservationId, onAdded));
            add(addButton);
            StyledDialog.lockCardWidth(this);
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            size.width = StyledDialog.cardWidth();
            return size;
        }

        private void addField(String label, JTextField field) {
            add(StyledDialog.fieldLabel(label));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(field);
            add(Box.createRigidArea(new Dimension(0, 12)));
        }

        private void submit(JDialog dialog, String reservationId, Runnable onAdded) {
            if (nationalIdField.getText().isBlank()
                    || nameField.getText().isBlank()
                    || surnameField.getText().isBlank()
                    || phoneField.getText().isBlank()) {
                AlertDialog.show(this, "Add Guest", "Please fill in national ID, name, surname and phone.");
                return;
            }

            try {
                ReservationDAO.addExtraGuest(
                        reservationId,
                        nationalIdField.getText().trim(),
                        nameField.getText().trim(),
                        surnameField.getText().trim(),
                        phoneField.getText().trim(),
                        emailField.getText().trim()
                );
                dialog.dispose();
                if (onAdded != null) {
                    onAdded.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Add Guest", e.getMessage(), new Color(184, 72, 64));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            StyledDialog.paintCard(this, g);
        }
    }
}
