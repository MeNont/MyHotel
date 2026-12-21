package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.GuestDAO;
import hotel_reservation_system.model.GuestModel;
import hotel_reservation_system.ui.component.AlertDialog;

public class GuestsPanel extends JPanel {

    private final JTextField searchField = new JTextField(16);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "NATIONAL ID", "NAME", "SURNAME", "PHONE", "EMAIL"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField emailField = new JTextField(14);
    private final JLabel reservationsLabel = new JLabel("Reservations: ");

    public GuestsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(createTopBar(), BorderLayout.NORTH);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedGuest();
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        loadGuests();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Guests");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        search.setOpaque(false);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> loadGuests());
        search.add(searchField);
        search.add(searchButton);

        top.add(title, BorderLayout.WEST);
        top.add(search, BorderLayout.EAST);
        return top;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.setOpaque(false);
        JButton updateButton = new JButton("Update Contact");
        updateButton.addActionListener(e -> updateContact());
        form.add(new JLabel("Phone"));
        form.add(phoneField);
        form.add(new JLabel("Email"));
        form.add(emailField);
        form.add(updateButton);

        bottom.add(form, BorderLayout.NORTH);
        bottom.add(reservationsLabel, BorderLayout.SOUTH);
        return bottom;
    }

    private void loadGuests() {
        try {
            tableModel.setRowCount(0);
            List<GuestModel> guests = GuestDAO.search(searchField.getText());
            for (GuestModel guest : guests) {
                tableModel.addRow(new Object[] {
                        guest.id(),
                        guest.nationalId(),
                        guest.name(),
                        guest.surname(),
                        guest.phone(),
                        guest.email()
                });
            }
            reservationsLabel.setText("Reservations: ");
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void showSelectedGuest() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }

        phoneField.setText(value(row, 4));
        emailField.setText(value(row, 5));

        try {
            List<String> ids = GuestDAO.reservationIds(value(row, 0));
            if (ids.isEmpty()) {
                reservationsLabel.setText("Reservations: none");
            } else {
                reservationsLabel.setText("Reservations: " + String.join(", ", ids));
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void updateContact() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select a guest first.");
            return;
        }
        if (phoneField.getText().isBlank()) {
            showError("Phone is required.");
            return;
        }

        try {
            GuestDAO.updateContact(value(row, 0), phoneField.getText().trim(), emailField.getText().trim());
            loadGuests();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private String value(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private void showError(String message) {
        AlertDialog.show(this, "Guests", message, new Color(184, 72, 64));
    }
}
