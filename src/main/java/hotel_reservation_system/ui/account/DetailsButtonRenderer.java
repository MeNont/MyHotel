package hotel_reservation_system.ui.account;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

import hotel_reservation_system.ui.component.RoundedButton;

class DetailsButtonRenderer extends JPanel implements TableCellRenderer {

    private final RoundedButton button = new RoundedButton("Details");

    DetailsButtonRenderer() {
        setLayout(new GridBagLayout());
        setOpaque(true);
        button.setPreferredSize(new Dimension(118, 36));
        add(button);
    }

    @Override
    public Component getTableCellRendererComponent(
            JTable table,
            Object value,
            boolean isSelected,
            boolean hasFocus,
            int row,
            int column
    ) {
        if (isSelected) {
            setBackground(new Color(232, 244, 251));
        } else if (row % 2 == 0) {
            setBackground(Color.WHITE);
        } else {
            setBackground(new Color(250, 251, 252));
        }
        return this;
    }
}
