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

import javax.swing.BorderFactory;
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
import hotel_reservation_system.ui.component.RoundedButton;

public class GuestsPanel extends JPanel {

    private final JTextField searchField = new JTextField(16);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ID", "NATIONAL ID", "NAME", "SURNAME", "PHONE", "EMAIL", ""}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final List<GuestModel> guests = new ArrayList<>();

    public GuestsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(createTopBar(), BorderLayout.NORTH);
        table.setRowHeight(48);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AccountTables.center(table);
        table.getColumnModel().getColumn(6).setCellRenderer(new DetailsButtonRenderer());
        table.getColumnModel().getColumn(6).setPreferredWidth(140);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int column = table.columnAtPoint(e.getPoint());
                if (column == 6 && row >= 0) {
                    openDetails(row);
                }
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        loadGuests();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Guests");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        search.setOpaque(false);
        RoundedButton searchButton = new RoundedButton("Search");
        searchButton.addActionListener(e -> loadGuests());
        search.add(searchField);
        search.add(searchButton);

        top.add(title, BorderLayout.WEST);
        top.add(search, BorderLayout.EAST);
        return top;
    }

    private void loadGuests() {
        try {
            tableModel.setRowCount(0);
            guests.clear();
            guests.addAll(GuestDAO.search(searchField.getText()));
            for (GuestModel guest : guests) {
                tableModel.addRow(new Object[] {
                        guest.id(),
                        guest.nationalId(),
                        guest.name(),
                        guest.surname(),
                        guest.phone(),
                        guest.email(),
                        "Details"
                });
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void openDetails(int row) {
        if (row < 0 || row >= guests.size()) {
            return;
        }
        table.setRowSelectionInterval(row, row);
        GuestDetailsDialog.show(this, guests.get(row), this::loadGuests);
    }

    private void showError(String message) {
        AlertDialog.show(this, "Guests", message, new Color(184, 72, 64));
    }
}
