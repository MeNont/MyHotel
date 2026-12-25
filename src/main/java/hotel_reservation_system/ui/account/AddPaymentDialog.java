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
import hotel_reservation_system.model.PaymentRow;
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

    static void showEdit(Component parent, PaymentRow payment, Runnable onUpdated) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new AddPaymentCard(dialog, payment, onUpdated));
        StyledDialog.show(dialog, parent);
    }

    private static void show(Component parent, String reservationId, String eventId, Runnable onAdded) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new AddPaymentCard(dialog, reservationId, eventId, null, onAdded));
        StyledDialog.show(dialog, parent);
    }

    private static final class AddPaymentCard extends JPanel {

        private final JComboBox<String> typeBox = new JComboBox<>(new String[] {
                "cash", "credit_card", "bank_transfer"
        });
        private final JTextField amountField = StyledDialog.textField();

        private AddPaymentCard(JDialog dialog, PaymentRow payment, Runnable onUpdated) {
            this(dialog, null, null, payment, onUpdated);
        }

        private AddPaymentCard(
                JDialog dialog,
                String reservationId,
                String eventId,
                PaymentRow payment,
                Runnable onSaved
        ) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            StyledDialog.fitCombo(typeBox);
            boolean editing = payment != null;
            String title = editing ? "Update Payment" : "Add Payment";
            if (editing) {
                typeBox.setSelectedItem(payment.type());
                amountField.setText(payment.amount().toPlainString());
            }

            add(StyledDialog.header(title, dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(StyledDialog.fieldLabel("Payment type"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(typeBox);
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(StyledDialog.fieldLabel("Amount"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(amountField);
            add(Box.createRigidArea(new Dimension(0, 16)));

            RoundedButton saveButton = new RoundedButton(title);
            StyledDialog.sizeButton(saveButton);
            saveButton.addActionListener(e -> submit(dialog, reservationId, eventId, payment, onSaved, title));
            add(saveButton);

            StyledDialog.lockCardWidth(this);
        }

        private void submit(
                JDialog dialog,
                String reservationId,
                String eventId,
                PaymentRow payment,
                Runnable onSaved,
                String title
        ) {
            BigDecimal amount;
            try {
                amount = new BigDecimal(amountField.getText().trim());
            } catch (NumberFormatException e) {
                AlertDialog.show(this, title, "Amount must be a number.");
                return;
            }
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                AlertDialog.show(this, title, "Amount must be greater than zero.");
                return;
            }

            try {
                if (payment == null) {
                    PaymentDAO.addPayment(
                            reservationId,
                            eventId,
                            (String) typeBox.getSelectedItem(),
                            amount
                    );
                } else {
                    PaymentDAO.updatePayment(
                            payment.id(),
                            (String) typeBox.getSelectedItem(),
                            amount
                    );
                }
                dialog.dispose();
                if (onSaved != null) {
                    onSaved.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, title, e.getMessage(), new Color(184, 72, 64));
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
