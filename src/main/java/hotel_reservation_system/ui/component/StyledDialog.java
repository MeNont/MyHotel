package hotel_reservation_system.ui.component;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import hotel_reservation_system.util.UITheme;

public final class StyledDialog {

    public static final int SHADOW = 14;
    public static final int ARC = 28;
    public static final int CONTENT_WIDTH = 420;

    private StyledDialog() {
    }

    public static JDialog create(Component parent) {
        Window owner = ownerOf(parent);
        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (IllegalArgumentException | UnsupportedOperationException ex) {
            dialog.setBackground(Color.WHITE);
        }
        dialog.getRootPane().setOpaque(false);
        dialog.getRootPane().setDoubleBuffered(true);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        return dialog;
    }

    public static void show(JDialog dialog, Component parent) {
        dialog.pack();
        dialog.setLocationRelativeTo(ownerOf(parent) != null ? ownerOf(parent) : parent);
        dialog.setVisible(true);
    }

    public static Window ownerOf(Component parent) {
        if (parent instanceof Window window) {
            return window;
        }
        return parent == null ? null : SwingUtilities.getWindowAncestor(parent);
    }

    public static void paintCard(JPanel panel, Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int cardW = panel.getWidth() - SHADOW;
        int cardH = panel.getHeight() - SHADOW;
        g2.setColor(new Color(0, 0, 0, 28));
        g2.fillRoundRect(5, 7, cardW, cardH, ARC, ARC);
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, cardW, cardH, ARC, ARC);
        g2.setColor(new Color(230, 230, 230));
        g2.drawRoundRect(0, 0, cardW - 1, cardH - 1, ARC, ARC);
        g2.dispose();
    }

    public static JPanel header(String title, Runnable onClose) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);
        fit(header, 32);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(new Color(30, 30, 30));

        JLabel closeLabel = new JLabel("×");
        closeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 22));
        closeLabel.setForeground(new Color(140, 140, 140));
        closeLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                onClose.run();
            }
        });

        header.add(titleLabel, BorderLayout.WEST);
        header.add(closeLabel, BorderLayout.EAST);
        return header;
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(30, 30, 30));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JLabel bodyLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        label.setForeground(new Color(90, 96, 102));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(new Color(40, 40, 40));
        field.setBackground(Color.WHITE);
        field.setCaretColor(UITheme.PRIMARY_COLOR);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        fit(field, 40);
        return field;
    }

    public static void sizeButton(RoundedButton button) {
        fit(button, 44);
    }

    public static void fit(JComponent component, int height) {
        Dimension size = new Dimension(CONTENT_WIDTH, height);
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        component.setPreferredSize(size);
        component.setMinimumSize(size);
        component.setMaximumSize(size);
    }

    public static void fitCombo(JComboBox<?> comboBox) {
        fit(comboBox, 36);
    }

    public static void fitLabel(JLabel label) {
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        int height = Math.max(20, label.getPreferredSize().height);
        Dimension size = new Dimension(CONTENT_WIDTH, height);
        label.setPreferredSize(size);
        label.setMinimumSize(new Dimension(CONTENT_WIDTH, height));
        label.setMaximumSize(new Dimension(CONTENT_WIDTH, Integer.MAX_VALUE));
    }

    public static int cardWidth() {
        return CONTENT_WIDTH + 28 + 28 + SHADOW;
    }

    public static void lockCardWidth(JPanel card) {
        card.setPreferredSize(new Dimension(cardWidth(), card.getPreferredSize().height));
        card.setMinimumSize(new Dimension(cardWidth(), 0));
        card.setMaximumSize(new Dimension(cardWidth(), Integer.MAX_VALUE));
    }
}
