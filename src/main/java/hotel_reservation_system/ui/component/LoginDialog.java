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
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import java.util.function.Consumer;

import hotel_reservation_system.menu.Login;
import hotel_reservation_system.util.UITheme;

public final class LoginDialog {

    private static final int SHADOW = 14;
    private static final int ARC = 28;
    private static final int CONTENT_WIDTH = 360;

    private LoginDialog() {
    }

    public static void show(Component parent, Consumer<String> onSuccess) {
        Window owner = ownerOf(parent);
        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (IllegalArgumentException | UnsupportedOperationException ex) {
            dialog.setBackground(Color.WHITE);
        }

        LoginCard card = new LoginCard(dialog::dispose, onSuccess);
        dialog.setContentPane(card);
        dialog.getRootPane().setOpaque(false);
        dialog.getRootPane().setDefaultButton(card.loginButton);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                card.usernameField.requestFocusInWindow();
            }
        });

        dialog.pack();
        dialog.setLocationRelativeTo(owner != null ? owner : parent);
        dialog.setVisible(true);
    }

    private static Window ownerOf(Component parent) {
        if (parent instanceof Window window) {
            return window;
        }
        return parent == null ? null : SwingUtilities.getWindowAncestor(parent);
    }

    private static final class LoginCard extends JPanel {

        private final JTextField usernameField;
        private final JPasswordField passwordField;
        private final JButton loginButton;

        private LoginCard(Runnable onClose, Consumer<String> onSuccess) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + SHADOW, 28 + SHADOW));

            add(createHeader(onClose));
            add(Box.createRigidArea(new Dimension(0, 8)));
            add(createSubtitle());
            add(Box.createRigidArea(new Dimension(0, 22)));

            add(createFieldLabel("Username"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            usernameField = createTextField();
            add(usernameField);
            add(Box.createRigidArea(new Dimension(0, 14)));

            add(createFieldLabel("Password"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            passwordField = createPasswordField();
            add(passwordField);
            add(Box.createRigidArea(new Dimension(0, 22)));

            loginButton = new RoundedButton("Login");
            loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            loginButton.setMaximumSize(new Dimension(CONTENT_WIDTH, 44));
            loginButton.setPreferredSize(new Dimension(CONTENT_WIDTH, 44));
            loginButton.addActionListener(e -> attemptLogin(onClose, onSuccess));
            add(loginButton);
        }

        private void attemptLogin(Runnable onClose, Consumer<String> onSuccess) {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            if (username.isBlank() || password.isEmpty()) {
                AlertDialog.show(this, "Login Failed", "Please enter username and password.");
                return;
            }

            String role;
            try {
                role = Login.loginRole(username, password);
            } catch (RuntimeException ex) {
                AlertDialog.show(
                        this,
                        "Login Failed",
                        "Could not sign in. Please try again.",
                        new Color(184, 72, 64)
                );
                return;
            }

            if (role == null) {
                AlertDialog.show(this, "Login Failed", "Username or password is incorrect.");
                return;
            }

            onClose.run();
            if (onSuccess != null) {
                onSuccess.accept(role);
            }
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

        private JPanel createHeader(Runnable onClose) {
            JPanel header = new JPanel(new BorderLayout());
            header.setOpaque(false);
            header.setAlignmentX(Component.LEFT_ALIGNMENT);
            header.setMaximumSize(new Dimension(CONTENT_WIDTH, 32));

            JLabel titleLabel = new JLabel("Login");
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

        private JLabel createSubtitle() {
            JLabel subtitle = new JLabel("Sign in to manage your stay.");
            subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            subtitle.setForeground(new Color(90, 96, 102));
            subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
            return subtitle;
        }

        private JLabel createFieldLabel(String text) {
            JLabel label = new JLabel(text);
            label.setFont(new Font("Segoe UI", Font.BOLD, 13));
            label.setForeground(new Color(30, 30, 30));
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            return label;
        }

        private JTextField createTextField() {
            JTextField field = new JTextField();
            styleField(field);
            return field;
        }

        private JPasswordField createPasswordField() {
            JPasswordField field = new JPasswordField();
            styleField(field);
            return field;
        }

        private void styleField(JTextField field) {
            field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            field.setForeground(new Color(40, 40, 40));
            field.setBackground(Color.WHITE);
            field.setCaretColor(UITheme.PRIMARY_COLOR);
            field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(220, 220, 220)),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            field.setAlignmentX(Component.LEFT_ALIGNMENT);
            field.setPreferredSize(new Dimension(CONTENT_WIDTH, 40));
            field.setMaximumSize(new Dimension(CONTENT_WIDTH, 40));
        }
    }
}
