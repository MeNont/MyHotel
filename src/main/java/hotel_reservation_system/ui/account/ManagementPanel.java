package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import hotel_reservation_system.database.ManagementDAO;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.util.Account;

public class ManagementPanel extends JPanel {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final boolean admin;
    private final JPanel sectionBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final JPanel formPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private final List<JTextField> fields = new ArrayList<>();
    private final JComboBox<String> catalogCategoryBox = new JComboBox<>();
    private final JComboBox<String> floorBox = new JComboBox<>();
    private final DefaultTableModel tableModel = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private String section = "Room categories";

    public ManagementPanel(String role) {
        this.admin = "admin".equals(role);

        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        sectionBar.setOpaque(false);
        addSectionButton("Room categories");
        addSectionButton("Room types");
        addSectionButton("Rooms");
        addSectionButton("Campaigns");
        addSectionButton("Service categories");
        addSectionButton("Catalog");
        addSectionButton("Event areas");
        if (admin) {
            addSectionButton("Users");
        }
        top.add(title, BorderLayout.NORTH);
        top.add(sectionBar, BorderLayout.SOUTH);

        table.setRowHeight(48);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AccountTables.center(table);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelection();
            }
        });

        formPanel.setOpaque(false);
        JPanel bottom = new JPanel(new BorderLayout(0, 8));
        bottom.setOpaque(false);
        bottom.add(formPanel, BorderLayout.CENTER);
        bottom.add(createActionBar(), BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        showSection(section);
    }

    private void addSectionButton(String name) {
        RoundedButton button = new RoundedButton(name);
        button.addActionListener(e -> showSection(name));
        sectionBar.add(button);
    }

    private JPanel createActionBar() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        RoundedButton addButton = new RoundedButton("Add");
        RoundedButton updateButton = new RoundedButton("Update");
        RoundedButton deleteButton = new RoundedButton("Delete");
        addButton.addActionListener(e -> save(false));
        updateButton.addActionListener(e -> save(true));
        deleteButton.addActionListener(e -> deleteSelected());
        actions.add(addButton);
        actions.add(updateButton);
        actions.add(deleteButton);
        return actions;
    }

    private void showSection(String name) {
        section = name;
        fields.clear();
        formPanel.removeAll();

        switch (section) {
            case "Room categories" -> addFields("Code", "Display name");
            case "Room types" -> addFields("ID", "Category", "Capacity", "Price", "Beds");
            case "Rooms" -> addRoomFields();
            case "Campaigns" -> addFields("ID", "Room type", "Type", "Discount", "Start", "End");
            case "Service categories" -> addFields("Category");
            case "Catalog" -> addCatalogFields();
            case "Event areas" -> addFields("ID", "Name", "Capacity", "Hourly price", "Daily price");
            case "Users" -> addFields("ID", "Username", "Password", "Role", "Active");
            default -> {
            }
        }

        formPanel.revalidate();
        formPanel.repaint();
        loadTable();
    }

    private void addFields(String... labels) {
        for (String label : labels) {
            JTextField field = new JTextField("Beds".equals(label) ? 32 : 10);
            fields.add(field);
            formPanel.add(new JLabel(label));
            formPanel.add(field);
        }
    }

    private void addRoomFields() {
        addFields("Number");
        formPanel.add(new JLabel("Floor"));
        floorBox.removeAllItems();
        try {
            for (String floor : ManagementDAO.listFloors()) {
                floorBox.addItem(floor);
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
        formPanel.add(floorBox);
        addFields("Type ID", "Status");
    }

    private void addCatalogFields() {
        addFields("ID");
        formPanel.add(new JLabel("Category"));
        catalogCategoryBox.removeAllItems();
        try {
            for (String[] row : ManagementDAO.listServiceCategories()) {
                catalogCategoryBox.addItem(row[0]);
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
        formPanel.add(catalogCategoryBox);
        addFields("Product", "Price");
    }

    private void loadTable() {
        try {
            List<String[]> rows;
            String[] columns;
            switch (section) {
                case "Room categories" -> {
                    columns = new String[] {"CODE", "DISPLAY NAME"};
                    rows = ManagementDAO.listRoomCategories();
                }
                case "Room types" -> {
                    columns = new String[] {"ID", "CATEGORY", "CAPACITY", "PRICE", "BEDS"};
                    rows = ManagementDAO.listRoomTypes();
                }
                case "Rooms" -> {
                    columns = new String[] {"NUMBER", "FLOOR", "TYPE", "STATUS"};
                    rows = ManagementDAO.listRooms();
                }
                case "Campaigns" -> {
                    columns = new String[] {"ID", "ROOM TYPE", "TYPE", "DISCOUNT", "START", "END"};
                    rows = ManagementDAO.listCampaigns();
                }
                case "Service categories" -> {
                    columns = new String[] {"CATEGORY"};
                    rows = ManagementDAO.listServiceCategories();
                }
                case "Catalog" -> {
                    columns = new String[] {"ID", "CATEGORY", "PRODUCT", "PRICE"};
                    rows = ManagementDAO.listCatalog();
                }
                case "Event areas" -> {
                    columns = new String[] {"ID", "NAME", "CAPACITY", "HOURLY", "DAILY"};
                    rows = ManagementDAO.listEventAreas();
                }
                case "Users" -> {
                    columns = new String[] {"ID", "USERNAME", "ROLE", "ACTIVE"};
                    rows = ManagementDAO.listUsers();
                }
                default -> {
                    return;
                }
            }

            tableModel.setDataVector(rows.toArray(new Object[0][]), columns);
            AccountTables.center(table);
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void fillFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }

        if ("Users".equals(section)) {
            fields.get(0).setText(value(row, 0));
            fields.get(1).setText(value(row, 1));
            fields.get(2).setText("");
            fields.get(3).setText(value(row, 2));
            fields.get(4).setText(value(row, 3));
            return;
        }

        if ("Rooms".equals(section)) {
            fields.get(0).setText(value(row, 0));
            floorBox.setSelectedItem(value(row, 1));
            fields.get(1).setText(value(row, 2));
            fields.get(2).setText(value(row, 3));
            return;
        }

        if ("Catalog".equals(section)) {
            fields.get(0).setText(value(row, 0));
            catalogCategoryBox.setSelectedItem(value(row, 1));
            fields.get(1).setText(value(row, 2));
            fields.get(2).setText(value(row, 3));
            return;
        }

        int count = Math.min(fields.size(), tableModel.getColumnCount());
        for (int i = 0; i < count; i++) {
            fields.get(i).setText(value(row, i));
        }
    }

    private void save(boolean update) {
        try {
            switch (section) {
                case "Room categories" -> ManagementDAO.saveRoomCategory(text(0), text(1), update);
                case "Room types" -> ManagementDAO.saveRoomType(
                        text(0), text(1), Integer.parseInt(text(2)), new BigDecimal(text(3)), text(4), update
                );
                case "Rooms" -> ManagementDAO.saveRoom(text(0), selectedFloor(), text(1), text(2), update);
                case "Campaigns" -> ManagementDAO.saveCampaign(
                        text(0),
                        text(1),
                        text(2),
                        new BigDecimal(text(3)),
                        parseTime(text(4)),
                        parseTime(text(5)),
                        update
                );
                case "Service categories" -> {
                    if (update) {
                        int row = table.getSelectedRow();
                        if (row < 0) {
                            showError("Select a row first.");
                            return;
                        }
                        ManagementDAO.updateServiceCategory(value(row, 0), text(0));
                    } else {
                        ManagementDAO.addServiceCategory(text(0));
                    }
                }
                case "Catalog" -> ManagementDAO.saveCatalog(
                        updateId(update),
                        catalogCategory(),
                        text(1),
                        new BigDecimal(text(2)),
                        update
                );
                case "Event areas" -> ManagementDAO.saveEventArea(
                        updateId(update),
                        text(1),
                        Integer.parseInt(text(2)),
                        new BigDecimal(text(3)),
                        new BigDecimal(text(4)),
                        update
                );
                case "Users" -> saveUser(update);
                default -> {
                    return;
                }
            }
            loadTable();
        } catch (NumberFormatException e) {
            showError("Check the numeric fields.");
        } catch (DateTimeParseException e) {
            showError("Use start and end as yyyy-MM-dd HH:mm.");
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void saveUser(boolean update) throws SQLException {
        if (!admin) {
            throw new SQLException("Only admin can manage users.");
        }

        String password = text(2);
        String passwordHash = null;
        if (!update || !password.isBlank()) {
            if (password.isBlank()) {
                throw new SQLException("Password is required for a new user.");
            }
            passwordHash = Account.hashPassword(password);
        }

        String activeText = text(4);
        boolean active = !("false".equalsIgnoreCase(activeText)
                || "f".equalsIgnoreCase(activeText)
                || "0".equals(activeText));
        ManagementDAO.saveUser(updateId(update), text(1), passwordHash, text(3), active, update);
    }

    private String updateId(boolean update) {
        if (!update) {
            return "";
        }
        int row = table.getSelectedRow();
        if (row >= 0) {
            return value(row, 0);
        }
        return text(0);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select a row first.");
            return;
        }

        String id = value(row, 0);
        try {
            switch (section) {
                case "Room categories" -> ManagementDAO.deleteRoomCategory(id);
                case "Room types" -> ManagementDAO.deleteRoomType(id);
                case "Rooms" -> ManagementDAO.deleteRoom(id);
                case "Campaigns" -> ManagementDAO.deleteCampaign(id);
                case "Service categories" -> ManagementDAO.deleteServiceCategory(id);
                case "Catalog" -> ManagementDAO.deleteCatalog(id);
                case "Event areas" -> ManagementDAO.deleteEventArea(id);
                case "Users" -> {
                    if (!admin) {
                        showError("Only admin can manage users.");
                        return;
                    }
                    ManagementDAO.deleteUser(id);
                }
                default -> {
                    return;
                }
            }
            loadTable();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private String text(int index) {
        return fields.get(index).getText().trim();
    }

    private String selectedFloor() throws SQLException {
        Object selected = floorBox.getSelectedItem();
        if (selected == null || selected.toString().isBlank()) {
            throw new SQLException("Select a floor.");
        }
        return selected.toString();
    }

    private String catalogCategory() throws SQLException {
        Object selected = catalogCategoryBox.getSelectedItem();
        if (selected == null || selected.toString().isBlank()) {
            throw new SQLException("Select a category.");
        }
        return selected.toString();
    }

    private String value(int row, int column) {
        Object value = tableModel.getValueAt(row, column);
        return value == null ? "" : value.toString();
    }

    private LocalDateTime parseTime(String text) {
        String normalized = text.replace('T', ' ');
        if (normalized.length() > 16) {
            normalized = normalized.substring(0, 16);
        }
        return LocalDateTime.parse(normalized, TIME_FORMAT);
    }

    private void showError(String message) {
        AlertDialog.show(this, "Management", message, new Color(184, 72, 64));
    }
}
