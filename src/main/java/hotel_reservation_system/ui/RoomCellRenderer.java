package hotel_reservation_system.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import hotel_reservation_system.util.UITheme;

class RoomCellRenderer extends JLabel implements TableCellRenderer {

    RoomCellRenderer() {
        setOpaque(true);
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 16));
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

        if (column == 0) {
            setFont(new Font("Segoe UI", Font.BOLD, 14));
        }
        if (column == 2 && (value == null || !value.toString().startsWith("<html>"))) {
            setForeground(UITheme.PRIMARY_COLOR);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
        }
        if (column == 4) {
            setForeground(new Color(35, 145, 95));
            setFont(new Font("Segoe UI", Font.BOLD, 14));
        }

        setHorizontalAlignment(SwingConstants.CENTER);
        return this;
    }
}
