package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

import hotel_reservation_system.database.ServiceDAO;
import hotel_reservation_system.model.CatalogItem;
import hotel_reservation_system.model.ServiceOrderRow;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class UpdateServiceDialog {

    private UpdateServiceDialog() {
    }

    static void show(Component parent, ServiceOrderRow order, Runnable onUpdated) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new UpdateServiceCard(dialog, order, onUpdated));
        StyledDialog.show(dialog, parent);
    }

    private static final class UpdateServiceCard extends JPanel {

        private final List<CatalogItem> catalog = new ArrayList<>();
        private final JComboBox<String> categoryBox = new JComboBox<>();
        private final JComboBox<CatalogItem> productBox = new JComboBox<>();
        private final JTextField quantityField = StyledDialog.textField();
        private boolean filling;

        private UpdateServiceCard(JDialog dialog, ServiceOrderRow order, Runnable onUpdated) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            StyledDialog.fitCombo(categoryBox);
            StyledDialog.fitCombo(productBox);
            quantityField.setText(String.valueOf(order.quantity()));

            add(StyledDialog.header("Update Service", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(StyledDialog.fieldLabel("Category"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(categoryBox);
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(StyledDialog.fieldLabel("Product"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(productBox);
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(StyledDialog.fieldLabel("Quantity"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(quantityField);
            add(Box.createRigidArea(new Dimension(0, 16)));

            RoundedButton updateButton = new RoundedButton("Update Service");
            StyledDialog.sizeButton(updateButton);
            updateButton.addActionListener(e -> submit(dialog, order, onUpdated));
            add(updateButton);

            categoryBox.addActionListener(e -> {
                if (!filling) {
                    fillProducts();
                }
            });

            try {
                catalog.addAll(ServiceDAO.catalog());
                filling = true;
                for (String category : ServiceDAO.categories()) {
                    categoryBox.addItem(category);
                }
                CatalogItem current = findItem(order.serviceId());
                if (current != null) {
                    categoryBox.setSelectedItem(current.category());
                }
                fillProducts();
                if (current != null) {
                    productBox.setSelectedItem(current);
                }
                filling = false;
            } catch (SQLException e) {
                filling = false;
                AlertDialog.show(this, "Update Service", e.getMessage(), new Color(184, 72, 64));
            }

            StyledDialog.lockCardWidth(this);
        }

        private CatalogItem findItem(String serviceId) {
            for (CatalogItem item : catalog) {
                if (item.id().equals(serviceId)) {
                    return item;
                }
            }
            return null;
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

        private void submit(JDialog dialog, ServiceOrderRow order, Runnable onUpdated) {
            CatalogItem item = (CatalogItem) productBox.getSelectedItem();
            if (item == null) {
                AlertDialog.show(this, "Update Service", "Select a product.");
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(quantityField.getText().trim());
            } catch (NumberFormatException e) {
                AlertDialog.show(this, "Update Service", "Quantity must be a number.");
                return;
            }
            if (quantity <= 0) {
                AlertDialog.show(this, "Update Service", "Quantity must be greater than zero.");
                return;
            }

            try {
                ServiceDAO.updateService(order.id(), item, quantity);
                dialog.dispose();
                if (onUpdated != null) {
                    onUpdated.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Update Service", e.getMessage(), new Color(184, 72, 64));
            }
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension size = super.getPreferredSize();
            size.width = StyledDialog.cardWidth();
            return size;
        }

        @Override
        protected void paintComponent(Graphics g) {
            StyledDialog.paintCard(this, g);
        }
    }
}
