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

import hotel_reservation_system.database.RoomDAO;
import hotel_reservation_system.model.RoomStatusRow;
import hotel_reservation_system.ui.component.AlertDialog;

public class RoomStatusPanel extends JPanel {

    private final JComboBox<String> statusFilter = new JComboBox<>(new String[] {
            "", "available", "occupied", "dirty", "maintenance"
    });
    private final JTextField floorField = new JTextField(6);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"ROOM", "FLOOR", "TYPE", "CATEGORY", "STATUS"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JComboBox<String> statusBox = new JComboBox<>(new String[] {
            "available", "occupied", "dirty", "maintenance"
    });

    public RoomStatusPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        add(createTopBar(), BorderLayout.NORTH);
        table.setRowHeight(28);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        loadRooms();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Room Status");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filters.setOpaque(false);
        JButton filterButton = new JButton("Filter");
        filterButton.addActionListener(e -> loadRooms());
        filters.add(new JLabel("Status"));
        filters.add(statusFilter);
        filters.add(new JLabel("Floor"));
        filters.add(floorField);
        filters.add(filterButton);

        top.add(title, BorderLayout.WEST);
        top.add(filters, BorderLayout.EAST);
        return top;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        JButton updateButton = new JButton("Update Status");
        updateButton.addActionListener(e -> updateStatus());
        bottom.add(new JLabel("New Status"));
        bottom.add(statusBox);
        bottom.add(updateButton);
        return bottom;
    }

    private void loadRooms() {
        try {
            tableModel.setRowCount(0);
            String status = (String) statusFilter.getSelectedItem();
            List<RoomStatusRow> rows = RoomDAO.listRooms(status, floorField.getText().trim());
            for (RoomStatusRow row : rows) {
                tableModel.addRow(new Object[] {
                        row.number(),
                        row.floor(),
                        row.typeId(),
                        row.categoryName(),
                        row.status()
                });
            }
        } catch (SQLException e) {
            AlertDialog.show(this, "Room Status", e.getMessage(), new Color(184, 72, 64));
        }
    }

    private void updateStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            AlertDialog.show(this, "Room Status", "Select a room first.", new Color(184, 72, 64));
            return;
        }

        try {
            RoomDAO.updateStatus(
                    tableModel.getValueAt(row, 0).toString(),
                    (String) statusBox.getSelectedItem()
            );
            loadRooms();
        } catch (SQLException e) {
            AlertDialog.show(this, "Room Status", e.getMessage(), new Color(184, 72, 64));
        }
    }
}
