package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.EventDAO;
import hotel_reservation_system.model.EventBookingRow;
import hotel_reservation_system.ui.component.AlertDialog;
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

    public EventsPanel() {
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JTable table = new JTable(tableModel);
        AccountTables.center(table);
        add(createTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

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
            AlertDialog.show(this, "Events", e.getMessage(), new Color(184, 72, 64));
        }
    }
}
