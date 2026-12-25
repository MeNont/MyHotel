package hotel_reservation_system.ui.component;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

public final class ConfirmDialog {

    private static final int SHADOW = 14;
    private static final int ARC = 28;
    private static final int CONTENT_WIDTH = 360;

    private ConfirmDialog() {
    }

    public static boolean show(Component parent, String title, String message) {
        Window owner = ownerOf(parent);
        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (IllegalArgumentException | UnsupportedOperationException ex) {
            dialog.setBackground(Color.WHITE);
        }

        boolean[] confirmed = {false};
        ConfirmCard card = new ConfirmCard(
                title,
                message,
                () -> {
                    confirmed[0] = true;
                    dialog.dispose();
                },
                dialog::dispose
        );
        dialog.setContentPane(card);
        dialog.getRootPane().setOpaque(false);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        dialog.pack();
        dialog.setLocationRelativeTo(owner != null ? owner : parent);
        dialog.setVisible(true);
        return confirmed[0];
    }

    private static Window ownerOf(Component parent) {
        if (parent instanceof Window window) {
            return window;
        }
        return parent == null ? null : SwingUtilities.getWindowAncestor(parent);
    }

    private static final class ConfirmCard extends JPanel {

        private ConfirmCard(String title, String message, Runnable onConfirm, Runnable onCancel) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(26, 28, 24 + SHADOW, 28 + SHADOW));

            String body = message == null || message.isBlank()
                    ? "Are you sure?"
                    : message;

            JPanel accentBar = new AccentBar();
            accentBar.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel titleLabel = new JLabel(title == null ? "" : title);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
            titleLabel.setForeground(new Color(30, 30, 30));
            titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JTextArea messageArea = new JTextArea(body);
            messageArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            messageArea.setForeground(new Color(90, 96, 102));
            messageArea.setLineWrap(true);
            messageArea.setWrapStyleWord(true);
            messageArea.setEditable(false);
            messageArea.setOpaque(false);
            messageArea.setFocusable(false);
            messageArea.setBorder(null);
            messageArea.setAlignmentX(Component.LEFT_ALIGNMENT);
            messageArea.setSize(new Dimension(CONTENT_WIDTH, Short.MAX_VALUE));
            int messageHeight = Math.max(
                    messageArea.getPreferredSize().height,
                    messageArea.getFontMetrics(messageArea.getFont()).getHeight()
            );
            Dimension messageSize = new Dimension(CONTENT_WIDTH, messageHeight);
            messageArea.setPreferredSize(messageSize);
            messageArea.setMinimumSize(messageSize);
            messageArea.setMaximumSize(messageSize);

            RoundedButton cancelButton = new RoundedButton("Cancel");
            cancelButton.addActionListener(e -> onCancel.run());
            RoundedButton confirmButton = new RoundedButton("Delete");
            confirmButton.addActionListener(e -> onConfirm.run());

            JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            actions.setOpaque(false);
            actions.setAlignmentX(Component.LEFT_ALIGNMENT);
            actions.add(cancelButton);
            actions.add(confirmButton);
            actions.setMaximumSize(new Dimension(
                    Integer.MAX_VALUE,
                    confirmButton.getPreferredSize().height
            ));

            add(accentBar);
            add(Box.createRigidArea(new Dimension(0, 16)));
            add(titleLabel);
            add(Box.createRigidArea(new Dimension(0, 8)));
            add(messageArea);
            add(Box.createRigidArea(new Dimension(0, 22)));
            add(actions);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            int cardW = getWidth() - SHADOW;
            int cardH = getHeight() - SHADOW;
            g2.setColor(new Color(0, 0, 0, 28));
            g2.fillRoundRect(5, 7, cardW, cardH, ARC, ARC);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, cardW, cardH, ARC, ARC);
            g2.setColor(new Color(230, 230, 230));
            g2.drawRoundRect(0, 0, cardW - 1, cardH - 1, ARC, ARC);
            g2.dispose();
        }
    }

    private static final class AccentBar extends JPanel {

        private AccentBar() {
            setOpaque(false);
            Dimension size = new Dimension(42, 5);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(new Color(184, 72, 64));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
        }
    }
}
