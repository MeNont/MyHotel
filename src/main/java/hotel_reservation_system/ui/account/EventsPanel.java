package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.EventDAO;
import hotel_reservation_system.model.EventAreaOption;
import hotel_reservation_system.model.EventBookingRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;

public class EventsPanel extends JPanel {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "AREA", "GUEST", "GUESTS", "PRICE", "START", "END"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JComboBox<EventAreaOption> areaBox = new JComboBox<>();
    private final JTextField nationalIdField = new JTextField(10);
    private final JTextField nameField = new JTextField(8);
    private final JTextField surnameField = new JTextField(8);
    private final JTextField phoneField = new JTextField(8);
    private final JTextField emailField = new JTextField(10);
    private final JTextField guestCountField = new JTextField(4);
    private final JTextField startField = new JTextField(12);
    private final JTextField endField = new JTextField(12);
    private final JTextField descriptionField = new JTextField(12);

    public EventsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Events");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        JTable table = new JTable(tableModel);
        AccountTables.center(table);
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createForm(), BorderLayout.SOUTH);

        loadAreas();
        loadBookings();
    }

    private JPanel createForm() {
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setOpaque(false);
        RoundedButton createButton = new RoundedButton("Create Event");
        createButton.addActionListener(e -> createBooking());

        form.add(new JLabel("Area"));
        form.add(areaBox);
        form.add(new JLabel("National ID"));
        form.add(nationalIdField);
        form.add(new JLabel("Name"));
        form.add(nameField);
        form.add(new JLabel("Surname"));
        form.add(surnameField);
        form.add(new JLabel("Phone"));
        form.add(phoneField);
        form.add(new JLabel("Email"));
        form.add(emailField);
        form.add(new JLabel("Guests"));
        form.add(guestCountField);
        form.add(new JLabel("Start"));
        form.add(startField);
        form.add(new JLabel("End"));
        form.add(endField);
        form.add(new JLabel("Description"));
        form.add(descriptionField);
        form.add(createButton);

        startField.setToolTipText("yyyy-MM-dd HH:mm");
        endField.setToolTipText("yyyy-MM-dd HH:mm");
        return form;
    }

    private void loadAreas() {
        try {
            areaBox.removeAllItems();
            List<EventAreaOption> areas = EventDAO.listAreas();
            for (EventAreaOption area : areas) {
                areaBox.addItem(area);
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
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
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void createBooking() {
        EventAreaOption area = (EventAreaOption) areaBox.getSelectedItem();
        if (area == null) {
            showError("Select an event area.");
            return;
        }
        if (nationalIdField.getText().isBlank()
                || nameField.getText().isBlank()
                || surnameField.getText().isBlank()
                || phoneField.getText().isBlank()) {
            showError("Please fill in national ID, name, surname and phone.");
            return;
        }

        int guestCount;
        try {
            guestCount = Integer.parseInt(guestCountField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Guest count must be a number.");
            return;
        }
        if (guestCount <= 0) {
            showError("Guest count must be greater than zero.");
            return;
        }

        LocalDateTime startTime;
        LocalDateTime endTime;
        try {
            startTime = LocalDateTime.parse(startField.getText().trim(), TIME_FORMAT);
            endTime = LocalDateTime.parse(endField.getText().trim(), TIME_FORMAT);
        } catch (DateTimeParseException e) {
            showError("Use start and end as yyyy-MM-dd HH:mm.");
            return;
        }
        if (!endTime.isAfter(startTime)) {
            showError("End time must be after start time.");
            return;
        }

        try {
            EventDAO.createBooking(
                    area.id(),
                    area.dailyPrice(),
                    nationalIdField.getText().trim(),
                    nameField.getText().trim(),
                    surnameField.getText().trim(),
                    phoneField.getText().trim(),
                    emailField.getText().trim(),
                    guestCount,
                    descriptionField.getText().trim(),
                    startTime,
                    endTime
            );
            loadBookings();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        AlertDialog.show(this, "Events", message, new Color(184, 72, 64));
    }
}
