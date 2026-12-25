package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.math.BigDecimal;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

import hotel_reservation_system.database.PaymentDAO;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class AddPaymentDialog {

    private AddPaymentDialog() {
    }

    static void show(Component parent, String reservationId, Runnable onAdded) {
        show(parent, reservationId, null, onAdded);
    }

    static void showForEvent(Component parent, String eventId, Runnable onAdded) {
        show(parent, null, eventId, onAdded);
    }

    private static void show(Component parent, String reservationId, String eventId, Runnable onAdded) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new AddPaymentCard(dialog, reservationId, eventId, onAdded));
        StyledDialog.show(dialog, parent);
    }

    private static final class AddPaymentCard extends JPanel {

        private final JComboBox<String> typeBox = new JComboBox<>(new String[] {
                "cash", "credit_card", "bank_transfer"
        });
        private final JTextField amountField = StyledDialog.textField();

        private AddPaymentCard(JDialog dialog, String reservationId, String eventId, Runnable onAdded) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            StyledDialog.fitCombo(typeBox);

            add(StyledDialog.header("Add Payment", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(StyledDialog.fieldLabel("Payment type"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(typeBox);
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(StyledDialog.fieldLabel("Amount"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(amountField);
            add(Box.createRigidArea(new Dimension(0, 16)));

            RoundedButton addButton = new RoundedButton("Add Payment");
            StyledDialog.sizeButton(addButton);
            addButton.addActionListener(e -> submit(dialog, reservationId, eventId, onAdded));
            add(addButton);

            StyledDialog.lockCardWidth(this);
        }

        private void submit(JDialog dialog, String reservationId, String eventId, Runnable onAdded) {
            BigDecimal amount;
            try {
                amount = new BigDecimal(amountField.getText().trim());
            } catch (NumberFormatException e) {
                AlertDialog.show(this, "Add Payment", "Amount must be a number.");
                return;
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                AlertDialog.show(this, "Add Payment", "Amount must be greater than zero.");
                return;
            }

            try {
                PaymentDAO.addPayment(
                        reservationId,
                        eventId,
                        (String) typeBox.getSelectedItem(),
                        amount
                );
                dialog.dispose();
                if (onAdded != null) {
                    onAdded.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Add Payment", e.getMessage(), new Color(184, 72, 64));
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
