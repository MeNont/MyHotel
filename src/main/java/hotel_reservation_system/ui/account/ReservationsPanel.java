package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.model.ReservationRow;
import hotel_reservation_system.ui.component.AlertDialog;

public class ReservationsPanel extends JPanel {

    private final JTextField searchField = new JTextField(16);
    private final DefaultTableModel tableModel = readOnlyModel(new String[] {
            "ID", "GUEST", "ROOM", "CHECK-IN", "CHECK-OUT", "GUESTS", "PRICE", "STATUS"
    });
    private final JTable table = new JTable(tableModel);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[] {
            "pending", "confirmed", "checked_in", "checked_out", "cancelled"
    });
    private final DefaultTableModel guestModel = readOnlyModel(new String[] {
            "ID", "NATIONAL ID", "NAME", "SURNAME", "PHONE"
    });
    private final JTextField nationalIdField = new JTextField(10);
    private final JTextField nameField = new JTextField(10);
    private final JTextField surnameField = new JTextField(10);
    private final JTextField phoneField = new JTextField(10);
    private final JTextField emailField = new JTextField(10);

    public ReservationsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(createTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadExtraGuests();
            }
        });

        loadReservations();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Reservations");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        search.setOpaque(false);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> loadReservations());
        search.add(searchField);
        search.add(searchButton);

        top.add(title, BorderLayout.WEST);
        top.add(search, BorderLayout.EAST);
        return top;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);

        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusRow.setOpaque(false);
        JButton updateButton = new JButton("Update Status");
        updateButton.addActionListener(e -> updateStatus());
        statusRow.add(new JLabel("Status"));
        statusRow.add(statusBox);
        statusRow.add(updateButton);

        JPanel guestForm = new JPanel(new FlowLayout(FlowLayout.LEFT));
        guestForm.setOpaque(false);
        JButton addGuestButton = new JButton("Add Guest");
        addGuestButton.addActionListener(e -> addExtraGuest());
        guestForm.add(new JLabel("National ID"));
        guestForm.add(nationalIdField);
        guestForm.add(new JLabel("Name"));
        guestForm.add(nameField);
        guestForm.add(new JLabel("Surname"));
        guestForm.add(surnameField);
        guestForm.add(new JLabel("Phone"));
        guestForm.add(phoneField);
        guestForm.add(new JLabel("Email"));
        guestForm.add(emailField);
        guestForm.add(addGuestButton);

        bottom.add(statusRow, BorderLayout.NORTH);
        bottom.add(new JScrollPane(new JTable(guestModel)), BorderLayout.CENTER);
        bottom.add(guestForm, BorderLayout.SOUTH);
        return bottom;
    }

    private void loadReservations() {
        try {
            tableModel.setRowCount(0);
            List<ReservationRow> rows = ReservationDAO.search(searchField.getText());
            for (ReservationRow row : rows) {
                tableModel.addRow(new Object[] {
                        row.id(),
                        row.guestName(),
                        row.roomNumber(),
                        row.checkIn(),
                        row.checkOut(),
                        row.guestCount(),
                        row.price(),
                        row.status()
                });
            }
            guestModel.setRowCount(0);
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void updateStatus() {
        String reservationId = selectedReservationId();
        if (reservationId == null) {
            showError("Select a reservation first.");
            return;
        }

        try {
            ReservationDAO.changeStatus(reservationId, (String) statusBox.getSelectedItem());
            loadReservations();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void loadExtraGuests() {
        guestModel.setRowCount(0);
        String reservationId = selectedReservationId();
        if (reservationId == null) {
            return;
        }

        try {
            List<GuestModel> guests = ReservationDAO.extraGuests(reservationId);
            for (GuestModel guest : guests) {
                guestModel.addRow(new Object[] {
                        guest.id(),
                        guest.nationalId(),
                        guest.name(),
                        guest.surname(),
                        guest.phone()
                });
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void addExtraGuest() {
        String reservationId = selectedReservationId();
        if (reservationId == null) {
            showError("Select a reservation first.");
            return;
        }
        if (nationalIdField.getText().isBlank()
                || nameField.getText().isBlank()
                || surnameField.getText().isBlank()
                || phoneField.getText().isBlank()) {
            showError("Please fill in national ID, name, surname and phone.");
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
            loadExtraGuests();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private String selectedReservationId() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return null;
        }
        return tableModel.getValueAt(row, 0).toString();
    }

    private void showError(String message) {
        AlertDialog.show(this, "Reservations", message, new Color(184, 72, 64));
    }

    private static DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }
}
