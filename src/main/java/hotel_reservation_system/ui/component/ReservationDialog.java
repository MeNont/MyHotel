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
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import hotel_reservation_system.database.ReservationDAO;
import hotel_reservation_system.model.RoomModel;
import hotel_reservation_system.model.SearchCriteria;
import hotel_reservation_system.util.UITheme;

public final class ReservationDialog {

    private static final int SHADOW = 14;
    private static final int ARC = 28;
    private static final int CONTENT_WIDTH = 360;
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private ReservationDialog() {
    }

    public static void show(
            Component parent,
            RoomModel room,
            SearchCriteria criteria,
            Runnable onReserved
    ) {
        Window owner = ownerOf(parent);
        JDialog dialog = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setUndecorated(true);
        dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        try {
            dialog.setBackground(new Color(0, 0, 0, 0));
        } catch (IllegalArgumentException | UnsupportedOperationException ex) {
            dialog.setBackground(Color.WHITE);
        }

        ReservationCard card = new ReservationCard(dialog::dispose, room, criteria, onReserved);
        dialog.setContentPane(card);
        dialog.getRootPane().setOpaque(false);
        dialog.getRootPane().setDefaultButton(card.reserveButton);
        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW
        );
        dialog.addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                card.nationalIdField.requestFocusInWindow();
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

    private static final class ReservationCard extends JPanel {

        private final JTextField nationalIdField;
        private final JTextField nameField;
        private final JTextField surnameField;
        private final JTextField phoneField;
        private final JTextField emailField;
        private final JButton reserveButton;

        private ReservationCard(
                Runnable onClose,
                RoomModel room,
                SearchCriteria criteria,
                Runnable onReserved
        ) {
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + SHADOW, 28 + SHADOW));

            add(createHeader(onClose));
            add(Box.createRigidArea(new Dimension(0, 8)));
            add(createSummary(room, criteria));
            add(Box.createRigidArea(new Dimension(0, 18)));

            add(createFieldLabel("National ID"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            nationalIdField = createTextField();
            add(nationalIdField);
            add(Box.createRigidArea(new Dimension(0, 12)));

            add(createFieldLabel("Name"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            nameField = createTextField();
            add(nameField);
            add(Box.createRigidArea(new Dimension(0, 12)));

            add(createFieldLabel("Surname"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            surnameField = createTextField();
            add(surnameField);
            add(Box.createRigidArea(new Dimension(0, 12)));

            add(createFieldLabel("Phone"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            phoneField = createTextField();
            add(phoneField);
            add(Box.createRigidArea(new Dimension(0, 12)));

            add(createFieldLabel("Email"));
            add(Box.createRigidArea(new Dimension(0, 6)));
            emailField = createTextField();
            add(emailField);
            add(Box.createRigidArea(new Dimension(0, 22)));

            reserveButton = new RoundedButton("Reserve");
            reserveButton.setAlignmentX(Component.LEFT_ALIGNMENT);
            reserveButton.setMaximumSize(new Dimension(CONTENT_WIDTH, 44));
            reserveButton.setPreferredSize(new Dimension(CONTENT_WIDTH, 44));
            reserveButton.addActionListener(e -> submit(onClose, room, criteria, onReserved));
            add(reserveButton);
        }

        private void submit(
                Runnable onClose,
                RoomModel room,
                SearchCriteria criteria,
                Runnable onReserved
        ) {
            String nationalId = nationalIdField.getText().trim();
            String name = nameField.getText().trim();
            String surname = surnameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            String validationMessage = validate(nationalId, name, surname, phone, email);
            if (validationMessage != null) {
                AlertDialog.show(this, "Invalid Reservation", validationMessage);
                return;
            }

            try {
                String reservationId = ReservationDAO.createBooking(
                        room.type_id(),
                        criteria.checkIn(),
                        criteria.checkOut(),
                        criteria.guestCount(),
                        nationalId,
                        name,
                        surname,
                        phone,
                        email
                );
                Window dialogWindow = SwingUtilities.getWindowAncestor(this);
                Window owner = dialogWindow == null ? null : dialogWindow.getOwner();
                onClose.run();
                AlertDialog.show(
                        owner != null ? owner : dialogWindow,
                        "Reservation Created",
                        "Reservation ID: " + reservationId
                );
                if (onReserved != null) {
                    onReserved.run();
                }
            } catch (SQLException ex) {
                AlertDialog.show(
                        this,
                        "Reservation Failed",
                        ex.getMessage(),
                        new Color(184, 72, 64)
                );
            }
        }

        private String validate(
                String nationalId,
                String name,
                String surname,
                String phone,
                String email
        ) {
            if (nationalId.isBlank() || name.isBlank() || surname.isBlank() || phone.isBlank()) {
                return "Please fill in national ID, name, surname and phone.";
            }
            if (nationalId.length() > 20) {
                return "National ID must be at most 20 characters.";
            }
            if (name.length() > 50 || surname.length() > 50) {
                return "Name and surname must be at most 50 characters.";
            }
            if (phone.length() > 15) {
                return "Phone must be at most 15 characters.";
            }
            if (email.length() > 50) {
                return "Email must be at most 50 characters.";
            }
            return null;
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
            header.setPreferredSize(new Dimension(CONTENT_WIDTH, 32));
            header.setMaximumSize(new Dimension(CONTENT_WIDTH, 32));

            JLabel titleLabel = new JLabel("Reserve");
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

        private JLabel createSummary(RoomModel room, SearchCriteria criteria) {
            long nights = ChronoUnit.DAYS.between(criteria.checkIn(), criteria.checkOut());
            BigDecimal originalTotal = room.nightlyPrice().multiply(BigDecimal.valueOf(nights));
            String priceText;
            if (room.hasCampaign()) {
                priceText = "<s>" + String.format("%.2f TL", originalTotal) + "</s> "
                        + "<font color='#23915F'><b>" + String.format("%.2f TL", room.campaignStayPrice()) + "</b></font>";
            } else {
                priceText = String.format("%.2f TL", originalTotal);
            }
            String text = room.display_name()
                    + "  ·  "
                    + criteria.checkIn().format(DATE_FORMATTER)
                    + " – "
                    + criteria.checkOut().format(DATE_FORMATTER)
                    + "  ·  "
                    + criteria.guestCount()
                    + " guests  ·  "
                    + priceText;

            JLabel summary = new JLabel("<html><body style='width:" + CONTENT_WIDTH + "px'>" + text + "</body></html>");
            summary.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            summary.setForeground(new Color(90, 96, 102));
            summary.setAlignmentX(Component.LEFT_ALIGNMENT);
            summary.setSize(new Dimension(CONTENT_WIDTH, Integer.MAX_VALUE));
            int summaryHeight = Math.max(summary.getPreferredSize().height, summary.getFontMetrics(summary.getFont()).getHeight());
            Dimension summarySize = new Dimension(CONTENT_WIDTH, summaryHeight);
            summary.setPreferredSize(summarySize);
            summary.setMinimumSize(summarySize);
            summary.setMaximumSize(summarySize);
            return summary;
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
            return field;
        }
    }
}
