package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import hotel_reservation_system.database.ServiceDAO;
import hotel_reservation_system.model.CatalogItem;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class AddServiceDialog {

    private AddServiceDialog() {
    }

    static void show(Component parent, String reservationId, Runnable onAdded) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new AddServiceCard(dialog, parent, reservationId, onAdded));
        StyledDialog.show(dialog, parent);
    }

    private static final class AddServiceCard extends JPanel {

        private final JDialog dialog;
        private final Component parent;
        private final String reservationId;
        private final Runnable onAdded;
        private final List<CatalogItem> catalog = new ArrayList<>();
        private final JLabel stepLabel = StyledDialog.bodyLabel("");
        private final JComboBox<String> categoryBox = new JComboBox<>();
        private final JComboBox<CatalogItem> productBox = new JComboBox<>();
        private final JTextField quantityField = StyledDialog.textField();
        private final JPanel categoryPanel = new JPanel();
        private final JPanel productPanel = new JPanel();
        private final JPanel quantityPanel = new JPanel();
        private final RoundedButton backButton = new RoundedButton("Back");
        private final RoundedButton nextButton = new RoundedButton("Next");
        private int step = 1;

        private AddServiceCard(JDialog dialog, Component parent, String reservationId, Runnable onAdded) {
            this.dialog = dialog;
            this.parent = parent;
            this.reservationId = reservationId;
            this.onAdded = onAdded;

            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            StyledDialog.fitCombo(categoryBox);
            StyledDialog.fitCombo(productBox);
            quantityField.setText("1");

            add(StyledDialog.header("Add Service", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(stepLabel);
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(stepPanel(categoryPanel, "Category", categoryBox));
            add(stepPanel(productPanel, "Product", productBox));
            add(stepPanel(quantityPanel, "Quantity", quantityField));
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(buttonRow());

            categoryBox.addActionListener(e -> fillProducts());
            backButton.addActionListener(e -> showStep(step - 1));
            nextButton.addActionListener(e -> goNext());

            try {
                catalog.addAll(ServiceDAO.catalog());
                for (String category : ServiceDAO.categories()) {
                    categoryBox.addItem(category);
                }
                fillProducts();
            } catch (SQLException e) {
                AlertDialog.show(this, "Add Service", e.getMessage(), new Color(184, 72, 64));
            }

            showStep(1);
            StyledDialog.lockCardWidth(this);
        }

        private JPanel stepPanel(JPanel panel, String label, Component field) {
            panel.setOpaque(false);
            panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
            panel.setAlignmentX(LEFT_ALIGNMENT);
            panel.add(StyledDialog.fieldLabel(label));
            panel.add(Box.createRigidArea(new Dimension(0, 6)));
            panel.add(field);
            return panel;
        }

        private JPanel buttonRow() {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
            row.setOpaque(false);
            row.setAlignmentX(LEFT_ALIGNMENT);
            sizeStepButton(backButton, 120);
            sizeStepButton(nextButton, 120);
            row.add(backButton);
            row.add(nextButton);
            row.setPreferredSize(new Dimension(StyledDialog.CONTENT_WIDTH, 44));
            row.setMaximumSize(new Dimension(StyledDialog.CONTENT_WIDTH, 44));
            return row;
        }

        private void sizeStepButton(RoundedButton button, int width) {
            Dimension size = new Dimension(width, 44);
            button.setPreferredSize(size);
            button.setMinimumSize(size);
            button.setMaximumSize(size);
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

        private void showStep(int nextStep) {
            step = nextStep;
            categoryPanel.setVisible(step == 1);
            productPanel.setVisible(step == 2);
            quantityPanel.setVisible(step == 3);
            backButton.setVisible(step > 1);
            nextButton.setText(step == 3 ? "Add Service" : "Next");
            sizeStepButton(nextButton, step == 3 ? 180 : 120);
            stepLabel.setText(switch (step) {
                case 1 -> "Step 1 of 3 · Category";
                case 2 -> "Step 2 of 3 · Product";
                default -> "Step 3 of 3 · Quantity";
            });
            StyledDialog.fitLabel(stepLabel);
            revalidate();
            repaint();
            dialog.pack();
            dialog.setLocationRelativeTo(StyledDialog.ownerOf(parent) != null ? StyledDialog.ownerOf(parent) : parent);
        }

        private void goNext() {
            if (step == 1) {
                if (categoryBox.getSelectedItem() == null) {
                    AlertDialog.show(this, "Add Service", "Select a category.");
                    return;
                }
                fillProducts();
                if (productBox.getItemCount() == 0) {
                    AlertDialog.show(this, "Add Service", "This category has no products.");
                    return;
                }
                showStep(2);
                return;
            }
            if (step == 2) {
                if (productBox.getSelectedItem() == null) {
                    AlertDialog.show(this, "Add Service", "Select a product.");
                    return;
                }
                showStep(3);
                return;
            }
            submit();
        }

        private void submit() {
            CatalogItem item = (CatalogItem) productBox.getSelectedItem();
            if (item == null) {
                AlertDialog.show(this, "Add Service", "Select a product.");
                return;
            }

            int quantity;
            try {
                quantity = Integer.parseInt(quantityField.getText().trim());
            } catch (NumberFormatException e) {
                AlertDialog.show(this, "Add Service", "Quantity must be a number.");
                return;
            }
            if (quantity <= 0) {
                AlertDialog.show(this, "Add Service", "Quantity must be greater than zero.");
                return;
            }

            try {
                ServiceDAO.addService(reservationId, item, quantity);
                dialog.dispose();
                if (onAdded != null) {
                    onAdded.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Add Service", e.getMessage(), new Color(184, 72, 64));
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
