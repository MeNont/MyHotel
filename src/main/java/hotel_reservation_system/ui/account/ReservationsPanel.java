package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.model.ReservationRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;

public class ReservationsPanel extends JPanel {

    private final JTextField searchField = new JTextField(16);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "GUEST", "ROOM", "CHECK-IN", "CHECK-OUT", "GUESTS", "PRICE", "STATUS", ""}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final List<ReservationRow> rows = new ArrayList<>();
    private final Consumer<String> onListPayments;
    private final Consumer<String> onListServices;

    public ReservationsPanel(Consumer<String> onListPayments, Consumer<String> onListServices) {
        this.onListPayments = onListPayments;
        this.onListServices = onListServices;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(createTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        table.setRowHeight(48);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AccountTables.center(table);
        table.getColumnModel().getColumn(8).setCellRenderer(new DetailsButtonRenderer());
        table.getColumnModel().getColumn(8).setPreferredWidth(140);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int column = table.columnAtPoint(e.getPoint());
                if (column == 8 && row >= 0) {
                    openDetails(row);
                }
            }
        });

        loadReservations();
    }

    public void reload() {
        loadReservations();
    }

    public void openCurrentForRoom(String roomNumber) {
        try {
            ReservationRow reservation = ReservationDAO.findCurrentByRoom(roomNumber);
            if (reservation == null) {
                showError("This room has no current reservation.");
                return;
            }

            searchField.setText(reservation.id());
            loadReservations();
            for (int i = 0; i < rows.size(); i++) {
                if (reservation.id().equals(rows.get(i).id())) {
                    table.setRowSelectionInterval(i, i);
                    openDetails(i);
                    return;
                }
            }
            ReservationDetailsDialog.show(
                    this, reservation, this::loadReservations, onListPayments, onListServices
            );
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Reservations");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        search.setOpaque(false);
        RoundedButton searchButton = new RoundedButton("Search");
        searchButton.addActionListener(e -> loadReservations());
        search.add(searchField);
        search.add(searchButton);

        top.add(title, BorderLayout.WEST);
        top.add(search, BorderLayout.EAST);
        return top;
    }

    private void loadReservations() {
        try {
            tableModel.setRowCount(0);
            rows.clear();
            rows.addAll(ReservationDAO.search(searchField.getText()));
            for (ReservationRow row : rows) {
                tableModel.addRow(new Object[] {
                        row.id(),
                        row.guestName(),
                        row.roomNumber(),
                        row.checkIn(),
                        row.checkOut(),
                        row.guestCount(),
                        row.price(),
                        row.status(),
                        "Details"
                });
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void openDetails(int row) {
        if (row < 0 || row >= rows.size()) {
            return;
        }
        table.setRowSelectionInterval(row, row);
        ReservationDetailsDialog.show(
                this, rows.get(row), this::loadReservations, onListPayments, onListServices
        );
    }

    private void showError(String message) {
        AlertDialog.show(this, "Reservations", message, new Color(184, 72, 64));
    }
}
