package hotel_reservation_system.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.RoomDAO;
import hotel_reservation_system.model.RoomModel;
import hotel_reservation_system.model.SearchCriteria;
import hotel_reservation_system.ui.account.StaffReservationDialog;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.ReservationDialog;

public class ResultsPanel extends JPanel {

    private final JLabel resultLabel;
    private final JTable roomTable;
    private final DefaultTableModel tableModel;
    private final List<RoomModel> rooms = new ArrayList<>();
    private SearchCriteria lastCriteria;
    private Runnable lastOnSettled;
    private String pendingError;
    private final boolean staffMode;

    public ResultsPanel() {
        this(false);
    }

    public ResultsPanel(boolean staffMode) {
        this.staffMode = staffMode;
        setLayout(new BorderLayout(0, 18));
        setOpaque(false);
        setAlignmentX(Component.CENTER_ALIGNMENT);
        if (!staffMode) {
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 500));
        }

        resultLabel = new JLabel("Available Rooms");
        resultLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        resultLabel.setForeground(new Color(30, 30, 30));

        tableModel = createTableModel();
        roomTable = createRoomTable(tableModel);

        add(createHeader(), BorderLayout.NORTH);
        add(createTableContainer(roomTable), BorderLayout.CENTER);
        setVisible(staffMode);
    }

    public void reveal() {
        setVisible(true);
        showPendingError();
    }

    public void searchRooms(SearchCriteria criteria, Runnable onSettled) {
        lastCriteria = criteria;
        lastOnSettled = onSettled;
        resultLabel.setText("Searching available rooms...");
        tableModel.setRowCount(0);
        rooms.clear();
        setWindowCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        SwingWorker<List<RoomModel>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<RoomModel> doInBackground() throws Exception {
                return RoomDAO.checkRoomsForBooking(
                        criteria.checkIn(),
                        criteria.checkOut(),
                        criteria.guestCount()
                );
            }

            @Override
            protected void done() {
                try {
                    List<RoomModel> rooms = get();
                    tableModel.setRowCount(0);
                    pendingError = null;

                    ResultsPanel.this.rooms.clear();
                    if (rooms.isEmpty()) {
                        resultLabel.setText("No available rooms found.");
                    } else {
                        resultLabel.setText("Available Rooms");
                        for (RoomModel room : rooms) {
                            ResultsPanel.this.rooms.add(room);
                            tableModel.addRow(new Object[] {
                                    room.display_name(),
                                    room.capacity() + " Guests",
                                    priceText(room, criteria),
                                    room.bedDescription(),
                                    room.availableCount(),
                                    "Reserve"
                            });
                        }
                    }
                } catch (Exception ex) {
                    resultLabel.setText("Something went wrong while searching.");
                    pendingError = ex.getMessage();
                    ex.printStackTrace();
                } finally {
                    setWindowCursor(Cursor.getDefaultCursor());
                    if (isVisible()) {
                        showPendingError();
                    }
                    if (onSettled != null) {
                        onSettled.run();
                    }
                }
            }
        };

        worker.execute();
    }

    private String priceText(RoomModel room, SearchCriteria criteria) {
        String original = String.format("%.2f TL", room.nightlyPrice());
        if (!room.hasCampaign()) {
            return original;
        }

        long nights = java.time.temporal.ChronoUnit.DAYS.between(criteria.checkIn(), criteria.checkOut());
        BigDecimal campaignNightly = room.campaignStayPrice()
                .divide(BigDecimal.valueOf(nights), 2, java.math.RoundingMode.HALF_UP);
        return "<html><s>" + original + "</s>&nbsp;&nbsp;<font color='#23915F'><b>"
                + String.format("%.2f TL", campaignNightly)
                + "</b></font></html>";
    }

    private void showPendingError() {
        if (pendingError == null) {
            return;
        }
        String message = pendingError;
        pendingError = null;
        AlertDialog.show(this, "Database Error", message, new Color(184, 72, 64));
    }

    private JPanel createHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.add(resultLabel);
        titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));

        headerPanel.add(titlePanel, BorderLayout.WEST);
        return headerPanel;
    }

    private DefaultTableModel createTableModel() {
        String[] columns = {
                "ROOM TYPE",
                "CAPACITY",
                "PRICE / NIGHT",
                "BED TYPE",
                "AVAILABLE",
                ""
        };

        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createRoomTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setForeground(new Color(55, 55, 55));
        table.setRowHeight(58);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(232, 244, 251));
        table.setSelectionForeground(new Color(30, 30, 30));

        table.setBorder(BorderFactory.createEmptyBorder());
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setForeground(new Color(115, 125, 135));
        table.getTableHeader().setBackground(new Color(247, 249, 251));
        table.getTableHeader().setPreferredSize(new Dimension(0, 48));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        table.getTableHeader().setDefaultRenderer(createHeaderRenderer());

        RoomCellRenderer renderer = new RoomCellRenderer();
        for (int i = 0; i < table.getColumnCount() - 1; i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        table.getColumnModel().getColumn(5).setCellRenderer(new ReserveButtonRenderer());

        table.getColumnModel().getColumn(0).setPreferredWidth(220);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(230);
        table.getColumnModel().getColumn(3).setPreferredWidth(170);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int column = table.columnAtPoint(e.getPoint());
                if (column == 5 && row >= 0) {
                    openReservationDialog(row);
                }
            }
        });
        return table;
    }

    private void openReservationDialog(int row) {
        if (lastCriteria == null || row < 0 || row >= rooms.size()) {
            return;
        }

        Runnable onReserved = () -> {
            if (lastCriteria != null) {
                searchRooms(lastCriteria, lastOnSettled);
            }
        };
        if (staffMode) {
            StaffReservationDialog.show(
                    this, rooms.get(row), lastCriteria, onReserved
            );
        } else {
            ReservationDialog.show(this, rooms.get(row), lastCriteria, onReserved);
        }
    }

    private JPanel createTableContainer(JTable table) {
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setViewportBorder(null);
        scrollPane.setBackground(Color.WHITE);
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        JPanel tableContainer = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 22, 22);
                g2.dispose();
            }
        };
        tableContainer.setOpaque(false);
        tableContainer.setBorder(BorderFactory.createEmptyBorder());
        tableContainer.add(scrollPane, BorderLayout.CENTER);
        return tableContainer;
    }

    private DefaultTableCellRenderer createHeaderRenderer() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean isSelected,
                    boolean hasFocus,
                    int row,
                    int column
            ) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column
                );
                label.setHorizontalAlignment(SwingConstants.CENTER);
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                label.setForeground(new Color(115, 125, 135));
                label.setBackground(new Color(247, 249, 251));
                label.setBorder(BorderFactory.createEmptyBorder());
                return label;
            }
        };
    }

    private void setWindowCursor(Cursor cursor) {
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) {
            window.setCursor(cursor);
        }
    }
}
