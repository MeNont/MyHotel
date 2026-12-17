
package hotel_reservation_system.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

import hotel_reservation_system.database.RoomDAO;
import hotel_reservation_system.model.RoomModel;
import hotel_reservation_system.util.UIComponents;
import hotel_reservation_system.util.UIComponents.SearchCriteria;

public class MainFrame extends JFrame {

    private JPanel resultsPanel;
    private JTable roomTable;
    private DefaultTableModel tableModel;
    private JLabel resultLabel;
    private JButton searchButton;

    public MainFrame() {
        setTitle("Hotel Reservation System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 752));
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        JPanel mainHolder = UIComponents.getMainHolder();

        // HEADER
        JPanel headerHolder = new JPanel(new BorderLayout());
        headerHolder.setOpaque(false);
        headerHolder.setMaximumSize(
            new Dimension(Integer.MAX_VALUE, 45)
        );
        headerHolder.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appNameLabel =
            UIComponents.getHeaderLabel("Hotel Reservation System");

        JButton loginButton = UIComponents.getButton("Login");

        headerHolder.add(appNameLabel, BorderLayout.WEST);
        headerHolder.add(loginButton, BorderLayout.EAST);

        // HERO BANNER
        String hotelImagePath =
            "/home/mertc/Projects/hotel_reservation/src/main/java/hotel_reservation_system/assets/hotel-background.png";

        JPanel bannerPanel = UIComponents.getHeroBanner(
            hotelImagePath,
            "Book your stay with us",
            "Find the best rooms and luxury suites",
            300
        );

        // SEARCH BAR
        JPanel searchBar = UIComponents.getSearchBar(
            this::searchRooms
        );

        JPanel heroWrapper = new JPanel(null) {

            @Override
            public void doLayout() {
                int w = getWidth();

                int bannerH = 300;
                int searchW = Math.min(820, w - 60);
                int searchH = 76;

                bannerPanel.setBounds(0, 0, w, bannerH);

                int searchX = (w - searchW) / 2;
                int searchY = bannerH - (searchH / 2);

                searchBar.setBounds(
                    searchX, searchY, searchW, searchH
                );
            }

            @Override
            public Dimension getPreferredSize() {
                int parentWidth = getParent() != null
                    ? getParent().getWidth()
                    : 1000;

                int availableWidth = Math.max(
                    200, parentWidth - 128
                );

                return new Dimension(availableWidth, 338);
            }

            @Override
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };

        heroWrapper.setOpaque(false);
        heroWrapper.setAlignmentX(Component.CENTER_ALIGNMENT);

        heroWrapper.add(searchBar);
        heroWrapper.add(bannerPanel);

        // RESULTS PANEL
        createResultsPanel();

        // MAIN LAYOUT
        mainHolder.add(headerHolder);
        mainHolder.add(Box.createRigidArea(new Dimension(0, 24)));
        mainHolder.add(heroWrapper);
        mainHolder.add(Box.createRigidArea(new Dimension(0, 30)));
        mainHolder.add(resultsPanel);

        add(mainHolder);
    }

    
private void createResultsPanel() {

    resultsPanel = new JPanel(new BorderLayout(0, 18));
    resultsPanel.setOpaque(false);
    resultsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

    resultsPanel.setMaximumSize(
        new Dimension(Integer.MAX_VALUE, 500)
    );

    // Section header
    JPanel headerPanel = new JPanel(new BorderLayout());
    headerPanel.setOpaque(false);

    JPanel titlePanel = new JPanel();
    titlePanel.setLayout(
        new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
    );
    titlePanel.setOpaque(false);

    resultLabel = new JLabel("Available Rooms");
    resultLabel.setFont(
        new Font("Segoe UI", Font.BOLD, 24)
    );
    resultLabel.setForeground(new Color(30, 30, 30));

    titlePanel.add(resultLabel);
    titlePanel.add(Box.createRigidArea(new Dimension(0, 5)));

    headerPanel.add(titlePanel, BorderLayout.WEST);

    // Table columns
    String[] columns = {
        "ROOM TYPE",
        "CAPACITY",
        "PRICE / NIGHT",
        "BED TYPE",
        "AVAILABLE"
    };

    tableModel = new DefaultTableModel(columns, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    roomTable = new JTable(tableModel);

    // Table styling
    roomTable.setFont(
        new Font("Segoe UI", Font.PLAIN, 14)
    );

    roomTable.setForeground(new Color(55, 55, 55));
    roomTable.setRowHeight(58);
    roomTable.setShowGrid(false);
    roomTable.setIntercellSpacing(new Dimension(0, 0));

    roomTable.setSelectionMode(
        ListSelectionModel.SINGLE_SELECTION
    );

    roomTable.setFillsViewportHeight(true);
    roomTable.setBackground(Color.WHITE);

    roomTable.setSelectionBackground(
        new Color(232, 244, 251)
    );

    roomTable.setSelectionForeground(
        new Color(30, 30, 30)
    );

    // Header styling
    roomTable.getTableHeader().setFont(
        new Font("Segoe UI", Font.BOLD, 12)
    );

    roomTable.getTableHeader().setForeground(
        new Color(115, 125, 135)
    );

    roomTable.getTableHeader().setBackground(
        new Color(247, 249, 251)
    );

    roomTable.getTableHeader().setPreferredSize(
        new Dimension(0, 48)
    );

    roomTable.getTableHeader().setReorderingAllowed(false);
    roomTable.getTableHeader().setBorder(
        BorderFactory.createMatteBorder(
            0, 0, 1, 0,
            new Color(235, 238, 241)
        )
    );

    // Custom cell renderer
    RoomCellRenderer renderer = new RoomCellRenderer();

    for (int i = 0; i < roomTable.getColumnCount(); i++) {
        roomTable.getColumnModel()
            .getColumn(i)
            .setCellRenderer(renderer);
    }

    // Column widths
    roomTable.getColumnModel().getColumn(0).setPreferredWidth(220);
    roomTable.getColumnModel().getColumn(1).setPreferredWidth(120);
    roomTable.getColumnModel().getColumn(2).setPreferredWidth(150);
    roomTable.getColumnModel().getColumn(3).setPreferredWidth(170);
    roomTable.getColumnModel().getColumn(4).setPreferredWidth(120);

    // Scroll pane
    JScrollPane scrollPane = new JScrollPane(roomTable);

    scrollPane.setBorder(null);
    scrollPane.setBackground(Color.WHITE);
    scrollPane.getViewport().setBackground(Color.WHITE);

    scrollPane.setHorizontalScrollBarPolicy(
        JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED
    );

    scrollPane.setVerticalScrollBarPolicy(
        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
    );

    // Rounded table container
    JPanel tableContainer = new JPanel(new BorderLayout()) {

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(Color.WHITE);
            g2.fillRoundRect(
                0, 0, getWidth(), getHeight(), 22, 22
            );

            g2.dispose();
        }
    };

    tableContainer.setOpaque(false);
    tableContainer.setBorder(
        BorderFactory.createEmptyBorder(1, 1, 1, 1)
    );

    scrollPane.setOpaque(false);
    scrollPane.getViewport().setOpaque(false);

    tableContainer.add(scrollPane, BorderLayout.CENTER);

    resultsPanel.add(headerPanel, BorderLayout.NORTH);
    resultsPanel.add(tableContainer, BorderLayout.CENTER);

    resultsPanel.setVisible(false);
    }


private static class RoomCellRenderer extends JLabel
        implements javax.swing.table.TableCellRenderer {

    public RoomCellRenderer() {
        setOpaque(true);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));

        setBorder(
            BorderFactory.createEmptyBorder(0, 16, 0, 16)
        );
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column) {

        setText(value != null ? value.toString() : "");

        if (isSelected) {
            setBackground(new Color(232, 244, 251));
        } else if (row % 2 == 0) {
            setBackground(Color.WHITE);
        } else {
            setBackground(new Color(250, 251, 252));
        }

        setForeground(new Color(55, 55, 55));
        setFont(new Font("Segoe UI", Font.PLAIN, 14));

        // Room type
        if (column == 0) {
            setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        // Price
        if (column == 2) {
            setForeground(UIComponents.PRIMARY_COLOR);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        // Available rooms
        if (column == 4) {
            setForeground(new Color(35, 145, 95));
            setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        return this;
    }
}


    private void searchRooms(SearchCriteria criteria) {

        resultsPanel.setVisible(true);

        resultLabel.setText("Searching available rooms...");

        tableModel.setRowCount(0);

        setCursor(
            Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR)
        );

        SwingWorker<List<RoomModel>, Void> worker =
            new SwingWorker<>() {

            @Override
            protected List<RoomModel> doInBackground()
                    throws Exception {

                return RoomDAO.checkRoomsForBooking(
                    criteria.checkIn,
                    criteria.checkOut,
                    criteria.guestCount
                );
            }

            @Override
            protected void done() {

                try {
                    List<RoomModel> rooms = get();

                    tableModel.setRowCount(0);

                    if (rooms.isEmpty()) {
                        resultLabel.setText(
                            "No available rooms found."
                        );
                    } else {

                        resultLabel.setText("Available Rooms");

                        for (RoomModel room : rooms) {

                            tableModel.addRow(new Object[] {
                                room.display_name(),
                                room.capacity() + " Guests",
                                String.format(
                                    "%.2f TL",
                                    room.nightlyPrice()
                                ),
                                room.bedDescription(),
                                room.availableCount()
                            });
                        }
                    }

                } catch (Exception ex) {

                    resultLabel.setText(
                        "Something went wrong while searching."
                    );

                    JOptionPane.showMessageDialog(
                        MainFrame.this,
                        ex.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                    );

                    ex.printStackTrace();

                } finally {

                    setCursor(
                        Cursor.getDefaultCursor()
                    );
                }
            }
        };

        worker.execute();
    }
}
