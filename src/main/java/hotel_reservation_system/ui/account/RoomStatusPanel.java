package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import hotel_reservation_system.database.RoomDAO;
import hotel_reservation_system.model.RoomStatusRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;

public class RoomStatusPanel extends JPanel {

    private final JComboBox<String> statusFilter = new JComboBox<>(new String[] {
            "", "available", "occupied", "dirty", "maintenance"
    });
    private final JTextField floorField = new JTextField(6);
    private final JPanel grid = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
    private final Consumer<String> onRoomClicked;

    public RoomStatusPanel(Consumer<String> onRoomClicked) {
        this.onRoomClicked = onRoomClicked;

        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        grid.setOpaque(false);
        JPanel gridHolder = new JPanel(new BorderLayout());
        gridHolder.setOpaque(false);
        gridHolder.add(grid, BorderLayout.NORTH);

        add(createTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(gridHolder), BorderLayout.CENTER);

        loadRooms();
    }

    public void reload() {
        loadRooms();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Room Status");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filters.setOpaque(false);
        RoundedButton filterButton = new RoundedButton("Filter");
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

    private void loadRooms() {
        try {
            grid.removeAll();
            String status = (String) statusFilter.getSelectedItem();
            List<RoomStatusRow> rows = RoomDAO.listRooms(status, floorField.getText().trim());
            for (RoomStatusRow row : rows) {
                grid.add(createRoomTile(row));
            }
            grid.revalidate();
            grid.repaint();
        } catch (SQLException e) {
            AlertDialog.show(this, "Room Status", e.getMessage(), new Color(184, 72, 64));
        }
    }

    private JPanel createRoomTile(RoomStatusRow room) {
        JPanel tile = new JPanel(new BorderLayout());
        tile.setPreferredSize(new Dimension(140, 100));
        tile.setBackground(colorFor(room.status()));
        tile.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        tile.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JLabel numberLabel = new JLabel(room.number(), SwingConstants.CENTER);
        numberLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        numberLabel.setForeground(Color.WHITE);

        JLabel infoLabel = new JLabel(
                "<html><center>Floor " + room.floor()
                        + "<br>" + room.categoryName()
                        + "<br>" + room.status()
                        + "</center></html>",
                SwingConstants.CENTER
        );
        infoLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        infoLabel.setForeground(Color.WHITE);

        tile.add(numberLabel, BorderLayout.NORTH);
        tile.add(infoLabel, BorderLayout.CENTER);

        MouseAdapter clickListener = new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (onRoomClicked != null) {
                    onRoomClicked.accept(room.number());
                }
            }
        };
        tile.addMouseListener(clickListener);
        numberLabel.addMouseListener(clickListener);
        infoLabel.addMouseListener(clickListener);
        numberLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        infoLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return tile;
    }

    private Color colorFor(String status) {
        if ("occupied".equals(status)) {
            return new Color(40, 128, 184);
        }
        if ("dirty".equals(status)) {
            return new Color(214, 146, 48);
        }
        if ("maintenance".equals(status)) {
            return new Color(120, 128, 136);
        }
        return new Color(35, 145, 95);
    }
}
