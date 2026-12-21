package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.sql.SQLException;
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
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class AddServiceDialog {

    private AddServiceDialog() {
    }

    static void show(Component parent, String reservationId, Runnable onAdded) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new AddServiceCard(dialog, reservationId, onAdded));
        StyledDialog.show(dialog, parent);
    }

    private static final class AddServiceCard extends JPanel {

        private final JComboBox<CatalogItem> catalogBox = new JComboBox<>();
        private final JTextField quantityField = StyledDialog.textField();

        private AddServiceCard(JDialog dialog, String reservationId, Runnable onAdded) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));

            StyledDialog.fitCombo(catalogBox);
            quantityField.setText("1");

            add(StyledDialog.header("Add Service", dialog::dispose));
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(StyledDialog.fieldLabel("Service"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(catalogBox);
            add(Box.createRigidArea(new Dimension(0, 12)));
            add(StyledDialog.fieldLabel("Quantity"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            add(quantityField);
            add(Box.createRigidArea(new Dimension(0, 16)));

            RoundedButton addButton = new RoundedButton("Add Service");
            StyledDialog.sizeButton(addButton);
            addButton.addActionListener(e -> submit(dialog, reservationId, onAdded));
            add(addButton);

            try {
                List<CatalogItem> items = ServiceDAO.catalog();
                for (CatalogItem item : items) {
                    catalogBox.addItem(item);
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Add Service", e.getMessage(), new Color(184, 72, 64));
            }

            StyledDialog.lockCardWidth(this);
        }

        private void submit(JDialog dialog, String reservationId, Runnable onAdded) {
            CatalogItem item = (CatalogItem) catalogBox.getSelectedItem();
            if (item == null) {
                AlertDialog.show(this, "Add Service", "Select a catalog item.");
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
