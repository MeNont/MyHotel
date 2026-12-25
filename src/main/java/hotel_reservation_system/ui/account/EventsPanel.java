package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.EventDAO;
import hotel_reservation_system.database.PaymentDAO;
import hotel_reservation_system.model.EventBookingRow;
import hotel_reservation_system.model.PaymentRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.ConfirmDialog;
import hotel_reservation_system.ui.component.RoundedButton;

public class EventsPanel extends JPanel {

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "AREA", "GUEST", "GUESTS", "PRICE", "START", "END"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final DefaultTableModel paymentModel = new DefaultTableModel(
            new String[] {"TYPE", "AMOUNT", "COMPLETED AT"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable paymentTable = new JTable(paymentModel);
    private final List<PaymentRow> payments = new ArrayList<>();
    private final JLabel paymentLabel = new JLabel("Select an event to see payments.");

    public EventsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        AccountTables.center(table);
        table.setRowHeight(48);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedPayments();
            }
        });

        paymentTable.setRowHeight(48);
        paymentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AccountTables.center(paymentTable);

        JPanel payments = new JPanel(new BorderLayout(0, 8));
        payments.setOpaque(false);
        payments.setPreferredSize(new Dimension(0, 280));
        payments.add(paymentLabel, BorderLayout.NORTH);
        payments.add(new JScrollPane(paymentTable), BorderLayout.CENTER);
        payments.add(createPaymentBar(), BorderLayout.SOUTH);

        add(createTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(payments, BorderLayout.SOUTH);

        loadBookings();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Events");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        RoundedButton createButton = new RoundedButton("Create Event");
        createButton.addActionListener(e -> CreateEventDialog.show(this, this::loadBookings));
        actions.add(createButton);

        top.add(title, BorderLayout.WEST);
        top.add(actions, BorderLayout.EAST);
        return top;
    }

    private JPanel createPaymentBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setOpaque(false);
        RoundedButton addButton = new RoundedButton("Add Payment");
        RoundedButton updateButton = new RoundedButton("Update");
        RoundedButton deleteButton = new RoundedButton("Delete");
        addButton.addActionListener(e -> addPayment());
        updateButton.addActionListener(e -> updateSelectedPayment());
        deleteButton.addActionListener(e -> deleteSelectedPayment());
        bar.add(addButton);
        bar.add(updateButton);
        bar.add(deleteButton);
        return bar;
    }

    private void loadBookings() {
        try {
            tableModel.setRowCount(0);
            List<EventBookingRow> rows = EventDAO.listBookings();
            for (EventBookingRow row : rows) {
                tableModel.addRow(new Object[] {
                        row.id(),
                        row.areaName(),
                        row.guestName(),
                        row.guestCount(),
                        row.price(),
                        row.startTime(),
                        row.endTime()
                });
            }
            paymentModel.setRowCount(0);
            payments.clear();
            paymentLabel.setText("Select an event to see payments.");
        } catch (SQLException e) {
            AlertDialog.show(this, "Events", e.getMessage(), new Color(184, 72, 64));
        }
    }

    private void loadSelectedPayments() {
        String eventId = selectedEventId();
        if (eventId == null) {
            paymentModel.setRowCount(0);
            payments.clear();
            paymentLabel.setText("Select an event to see payments.");
            return;
        }

        try {
            paymentModel.setRowCount(0);
            payments.clear();
            List<PaymentRow> rows = PaymentDAO.listForEvent(eventId);
            payments.addAll(rows);
            BigDecimal paid = BigDecimal.ZERO;
            for (PaymentRow row : rows) {
                paymentModel.addRow(new Object[] {
                        row.type(),
                        row.amount(),
                        row.completedAt()
                });
                paid = paid.add(row.amount());
            }
            BigDecimal price = new BigDecimal(tableModel.getValueAt(table.getSelectedRow(), 4).toString());
            BigDecimal remaining = price.subtract(paid);
            paymentLabel.setText(
                    "Payments for " + eventId
                            + "    Price: " + price
                            + "    Paid: " + paid
                            + "    Remaining: " + remaining
            );
        } catch (SQLException e) {
            AlertDialog.show(this, "Events", e.getMessage(), new Color(184, 72, 64));
        }
    }

    private void addPayment() {
        String eventId = selectedEventId();
        if (eventId == null) {
            AlertDialog.show(this, "Events", "Select an event first.", new Color(184, 72, 64));
            return;
        }
        AddPaymentDialog.showForEvent(this, eventId, this::loadSelectedPayments);
    }

    private void updateSelectedPayment() {
        PaymentRow payment = selectedPayment();
        if (payment == null) {
            AlertDialog.show(this, "Events", "Select a payment first.", new Color(184, 72, 64));
            return;
        }
        AddPaymentDialog.showEdit(this, payment, this::loadSelectedPayments);
    }

    private void deleteSelectedPayment() {
        PaymentRow payment = selectedPayment();
        if (payment == null) {
            AlertDialog.show(this, "Events", "Select a payment first.", new Color(184, 72, 64));
            return;
        }
        if (!ConfirmDialog.show(this, "Delete Payment", "Delete this payment?")) {
            return;
        }
        try {
            PaymentDAO.deletePayment(payment.id());
            loadSelectedPayments();
        } catch (SQLException e) {
            AlertDialog.show(this, "Events", e.getMessage(), new Color(184, 72, 64));
        }
    }

    private PaymentRow selectedPayment() {
        int row = paymentTable.getSelectedRow();
        if (row < 0 || row >= payments.size()) {
            return null;
        }
        return payments.get(row);
    }

    private String selectedEventId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        Object value = tableModel.getValueAt(row, 0);
        return value == null ? null : value.toString();
    }
}
