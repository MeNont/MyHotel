package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.SQLException;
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

import hotel_reservation_system.database.ServiceDAO;
import hotel_reservation_system.model.CatalogItem;
import hotel_reservation_system.model.ServiceOrderRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.ConfirmDialog;
import hotel_reservation_system.ui.component.RoundedButton;

public class ServicesPanel extends JPanel {

    private final JTextField reservationField = new JTextField(10);
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[] {"PRODUCT", "QUANTITY", "PRICE"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);
    private final List<ServiceOrderRow> orders = new ArrayList<>();
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JComboBox<CatalogItem> productBox = new JComboBox<>();
    private final JTextField quantityField = new JTextField(4);
    private final List<CatalogItem> catalog = new ArrayList<>();
    private final boolean lockedToReservation;
    private Runnable onChanged;

    public ServicesPanel() {
        this(false);
    }

    public ServicesPanel(boolean lockedToReservation) {
        this.lockedToReservation = lockedToReservation;
        setLayout(new BorderLayout(0, 12));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(lockedToReservation ? 12 : 24, lockedToReservation ? 0 : 24, 12, 0));

        table.setRowHeight(48);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AccountTables.center(table);
        add(createTopBar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(createBottomBar(), BorderLayout.SOUTH);

        categoryBox.addActionListener(e -> fillProducts());
        if (!lockedToReservation) {
            loadCatalog();
        }
    }

    public void setOnChanged(Runnable onChanged) {
        this.onChanged = onChanged;
    }

    public void showReservation(String reservationId) {
        reservationField.setText(reservationId);
        loadServices();
    }

    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel title = new JLabel("Services");
        title.setFont(new Font("Segoe UI", Font.BOLD, lockedToReservation ? 18 : 24));
        top.add(title, BorderLayout.WEST);

        if (!lockedToReservation) {
            JPanel search = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            search.setOpaque(false);
            RoundedButton loadButton = new RoundedButton("Load");
            loadButton.addActionListener(e -> loadServices());
            search.add(new JLabel("Reservation ID"));
            search.add(reservationField);
            search.add(loadButton);
            top.add(search, BorderLayout.EAST);
        }
        return top;
    }

    private JPanel createBottomBar() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false);
        RoundedButton addButton = new RoundedButton("Add Service");
        RoundedButton updateButton = new RoundedButton("Update");
        RoundedButton deleteButton = new RoundedButton("Delete");
        if (lockedToReservation) {
            addButton.addActionListener(e -> AddServiceDialog.show(this, reservationField.getText().trim(), this::afterChange));
        } else {
            addButton.addActionListener(e -> addService());
            bottom.add(new JLabel("Category"));
            bottom.add(categoryBox);
            bottom.add(new JLabel("Product"));
            bottom.add(productBox);
            bottom.add(new JLabel("Quantity"));
            bottom.add(quantityField);
        }
        updateButton.addActionListener(e -> updateSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        bottom.add(addButton);
        bottom.add(updateButton);
        bottom.add(deleteButton);
        return bottom;
    }

    private void loadCatalog() {
        try {
            catalog.clear();
            catalog.addAll(ServiceDAO.catalog());
            categoryBox.removeAllItems();
            for (String category : ServiceDAO.categories()) {
                categoryBox.addItem(category);
            }
            fillProducts();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void fillProducts() {
        productBox.removeAllItems();
        String category = (String) categoryBox.getSelectedItem();
        if (category == null) {
            return;
        }
        for (CatalogItem item : catalog) {
            if (category.equals(item.category())) {
                productBox.addItem(item);
            }
        }
    }

    private void loadServices() {
        String reservationId = reservationField.getText().trim();
        if (reservationId.isEmpty()) {
            showError("Enter a reservation ID.");
            return;
        }

        try {
            tableModel.setRowCount(0);
            orders.clear();
            List<ServiceOrderRow> rows = ServiceDAO.listForReservation(reservationId);
            orders.addAll(rows);
            for (ServiceOrderRow row : rows) {
                tableModel.addRow(new Object[] {
                        row.product(),
                        row.quantity(),
                        row.price()
                });
            }
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void addService() {
        String reservationId = reservationField.getText().trim();
        CatalogItem item = (CatalogItem) productBox.getSelectedItem();
        if (reservationId.isEmpty()) {
            showError("Enter a reservation ID.");
            return;
        }
        if (categoryBox.getSelectedItem() == null) {
            showError("Select a category.");
            return;
        }
        if (item == null) {
            showError("Select a product.");
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Quantity must be a number.");
            return;
        }
        if (quantity <= 0) {
            showError("Quantity must be greater than zero.");
            return;
        }

        try {
            ServiceDAO.addService(reservationId, item, quantity);
            quantityField.setText("");
            afterChange();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private void updateSelected() {
        ServiceOrderRow order = selectedOrder();
        if (order == null) {
            showError("Select a service first.");
            return;
        }
        UpdateServiceDialog.show(this, order, this::afterChange);
    }

    private void deleteSelected() {
        ServiceOrderRow order = selectedOrder();
        if (order == null) {
            showError("Select a service first.");
            return;
        }
        if (!ConfirmDialog.show(this, "Delete Service", "Delete this service?")) {
            return;
        }
        try {
            ServiceDAO.deleteService(order.id());
            afterChange();
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    private ServiceOrderRow selectedOrder() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= orders.size()) {
            return null;
        }
        return orders.get(row);
    }

    private void afterChange() {
        loadServices();
        if (onChanged != null) {
            onChanged.run();
        }
    }

    private void showError(String message) {
        AlertDialog.show(this, "Services", message, new Color(184, 72, 64));
    }
}
