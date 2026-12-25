package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.PaymentDAO;
import hotel_reservation_system.model.PaymentRow;
import hotel_reservation_system.model.PaymentSummary;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;

public class PaymentsPanel extends JPanel {

    private final JTextField reservationField = new JTextField(10);
    private final JTextField eventField = new JTextField(10);
    private final JLabel summaryLabel = new JLabel("Summary: ");
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "TYPE", "AMOUNT", "COMPLETED AT"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JComboBox<String> typeBox = new JComboBox<>(new String[] {
            "cash", "credit_card", "bank_transfer"
    });
    private final JTextField amountField = new JTextField(8);
    private final boolean lockedToReservation;
    private Runnable onChanged;

    public PaymentsPanel() {
        this(false);
    }

    public PaymentsPanel(boolean lockedToReservation) {
        this.lockedToReservation = lockedToReservation;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(lockedToReservation ? 12 : 24, lockedToReservation ? 0 : 24, 12, 0));

        JTable table = new JTable(tableModel);
        table.setRowHeight(48);
        AccountTables.center(table);
        add(createTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);
    }

    public void setOnChanged(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    public void showReservation(String reservationId) {
        reservationField.setText(reservationId);
        eventField.setText("");
        loadPayments();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);

        JLabel title = new JLabel("Payments");
        title.setFont(new Font("Segoe UI", Font.BOLD, lockedToReservation ? 18 : 24));

        top.add(title, BorderLayout.NORTH);
        if (!lockedToReservation) {
            JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT));
            search.setOpaque(false);
            RoundedButton loadButton = new RoundedButton("Load");
            loadButton.addActionListener(e -> loadPayments());
            search.add(new JLabel("Reservation ID"));
            search.add(reservationField);
            search.add(new JLabel("Event ID"));
            search.add(eventField);
            search.add(loadButton);
            top.add(search, BorderLayout.CENTER);
        }
        top.add(summaryLabel, BorderLayout.SOUTH);
        return top;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        RoundedButton addButton = new RoundedButton("Add Payment");
        if (lockedToReservation) {
            addButton.addActionListener(e -> AddPaymentDialog.show(this, reservationField.getText().trim(), () -> {
                loadPayments();
                if (onChanged != null) {
                    onChanged.run();
                }
            }));
        } else {
            bottom.setLayout(new FlowLayout(FlowLayout.LEFT));
            addButton.addActionListener(e -> addPayment());
            bottom.add(new JLabel("Type"));
            bottom.add(typeBox);
            bottom.add(new JLabel("Amount"));
            bottom.add(amountField);
        }
        bottom.add(addButton);
        return bottom;
    }

    private void loadPayments() {
        String reservationId = reservationField.getText().trim();
        String eventId = eventField.getText().trim();
        if (reservationId.isEmpty() == eventId.isEmpty()) {
            showError("Enter either a reservation ID or an event ID.");
            return;
        }

        try {
            tableModel.setRowCount(0);
            List<PaymentRow> rows = reservationId.isEmpty()
                    ? PaymentDAO.listForEvent(eventId)
                    : PaymentDAO.listForReservation(reservationId);
            for (PaymentRow row : rows) {
                tableModel.addRow(new Object[] {
                        row.id(),
                        row.type(),
                        row.amount(),
                        row.completedAt()
                });
            }

            if (reservationId.isEmpty()) {
                summaryLabel.setText("Summary: event payments");
            } else {
                PaymentSummary summary = PaymentDAO.reservationSummary(reservationId);
                summaryLabel.setText("<html>"
                        + "Room: " + summary.roomPrice()
                        + "<br>Services: " + summary.serviceTotal()
                        + "<br>Paid: " + summary.paid()
                        + "<br>Remaining: " + summary.remaining()
                        + "</html>");
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void addPayment() {
        String reservationId = reservationField.getText().trim();
        String eventId = eventField.getText().trim();
        if (reservationId.isEmpty() == eventId.isEmpty()) {
            showError("Enter either a reservation ID or an event ID.");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Amount must be a number.");
            return;
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            showError("Amount must be greater than zero.");
            return;
        }

        try {
            PaymentDAO.addPayment(
                    reservationId.isEmpty() ? null : reservationId,
                    eventId.isEmpty() ? null : eventId,
                    (String) typeBox.getSelectedItem(),
                    amount
            );
            amountField.setText("");
            loadPayments();
            if (onChanged != null) {
                onChanged.run();
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        AlertDialog.show(this, "Payments", message, new Color(184, 72, 64));
    }
}
