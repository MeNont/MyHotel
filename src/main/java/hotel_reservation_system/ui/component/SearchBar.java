package hotel_reservation_system.ui.component;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import hotel_reservation_system.model.SearchCriteria;
import hotel_reservation_system.util.DatePickerPopup;
import hotel_reservation_system.util.UITheme;

public class SearchBar extends JPanel {

    private static final Font FIELD_TITLE_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    public SearchBar(Consumer<SearchCriteria> onSearch) {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(12, 32, 16, 16));

        JTextField checkInField = createDateField();
        add(createFieldPanel("Check-in", checkInField));
        add(createVerticalSeparator());

        JTextField checkOutField = createDateField();
        add(createFieldPanel("Check-out", checkOutField));
        add(createVerticalSeparator());

        JTextField guestField = createSearchField("2");
        add(createFieldPanel("Guests", guestField));
        add(Box.createRigidArea(new Dimension(12, 0)));

        JButton searchButton = new SearchIconButton();
        searchButton.addActionListener(e ->
                submitSearch(checkInField, checkOutField, guestField, onSearch)
        );
        add(searchButton);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.setColor(new Color(0, 0, 0, 25));
        g2.fillRoundRect(2, 4, getWidth() - 4, getHeight() - 4, 76, 76);

        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 2, getHeight() - 4, 76, 76);

        g2.setColor(new Color(230, 230, 230));
        g2.drawRoundRect(0, 0, getWidth() - 2, getHeight() - 4, 76, 76);
        g2.dispose();
    }

    private void submitSearch(
            JTextField checkInField,
            JTextField checkOutField,
            JTextField guestField,
            Consumer<SearchCriteria> onSearch
    ) {
        try {
            if (checkInField.getText().isBlank()
                    || checkOutField.getText().isBlank()
                    || guestField.getText().isBlank()
                    || checkInField.getText().equals("Add date")
                    || checkOutField.getText().equals("Add date")) {
                throw new IllegalArgumentException("Please fill in all search fields.");
            }

            LocalDate checkIn = LocalDate.parse(checkInField.getText(), DATE_FORMATTER);
            LocalDate checkOut = LocalDate.parse(checkOutField.getText(), DATE_FORMATTER);
            int guestCount = Integer.parseInt(guestField.getText().trim());

            if (checkIn.isBefore(LocalDate.now())) {
                throw new IllegalArgumentException("Check-in date cannot be in the past.");
            }
            if (!checkOut.isAfter(checkIn)) {
                throw new IllegalArgumentException("Check-out must be after check-in.");
            }
            if (guestCount < 1 || guestCount > 9) {
                throw new IllegalArgumentException("Guest count must be between 1 and 9.");
            }

            onSearch.accept(new SearchCriteria(checkIn, checkOut, guestCount));
        } catch (DateTimeParseException ex) {
            showValidationMessage("Please select valid dates.");
        } catch (NumberFormatException ex) {
            showValidationMessage("Guest count must be a number.");
        } catch (IllegalArgumentException ex) {
            showValidationMessage(ex.getMessage());
        }
    }

    private JPanel createFieldPanel(String title, JTextField field) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel label = new JLabel(title);
        label.setFont(FIELD_TITLE_FONT);
        label.setForeground(new Color(30, 30, 30));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createRigidArea(new Dimension(0, 2)));
        panel.add(field);
        return panel;
    }

    private JTextField createDateField() {
        JTextField dateField = new JTextField("Add date");
        dateField.setFont(FIELD_FONT);
        dateField.setForeground(new Color(150, 150, 150));
        dateField.setBorder(null);
        dateField.setOpaque(false);
        dateField.setEditable(false);
        dateField.setCursor(new Cursor(Cursor.HAND_CURSOR));

        DatePickerPopup datePicker = new DatePickerPopup(dateField);
        dateField.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                datePicker.show(dateField, 0, dateField.getHeight() + 8);
            }
        });
        return dateField;
    }

    private JTextField createSearchField(String value) {
        JTextField field = new JTextField(value);
        field.setFont(FIELD_FONT);
        field.setForeground(new Color(40, 40, 40));
        field.setBorder(null);
        field.setOpaque(false);
        return field;
    }

    private Component createVerticalSeparator() {
        JPanel sepWrapper = new JPanel(new BorderLayout());
        sepWrapper.setOpaque(false);
        sepWrapper.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));
        sepWrapper.setMaximumSize(new Dimension(29, 44));

        JSeparator separator = new JSeparator(SwingConstants.VERTICAL);
        separator.setForeground(new Color(225, 225, 225));
        sepWrapper.add(separator, BorderLayout.CENTER);
        return sepWrapper;
    }

    private void showValidationMessage(String message) {
        JOptionPane.showMessageDialog(
                this,
                message,
                "Invalid Search",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private static class SearchIconButton extends JButton {

        SearchIconButton() {
            Dimension size = new Dimension(48, 48);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            if (getModel().isPressed()) {
                g2.setColor(UITheme.PRIMARY_COLOR.darker());
            } else if (getModel().isRollover()) {
                g2.setColor(UITheme.HOVER_COLOR);
            } else {
                g2.setColor(UITheme.PRIMARY_COLOR);
            }

            g2.fillOval(0, 0, getWidth(), getHeight());
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(
                    2.2f,
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;
            g2.drawLine(cx - 6, cy, cx + 6, cy);
            g2.drawLine(cx + 1, cy - 5, cx + 6, cy);
            g2.drawLine(cx + 1, cy + 5, cx + 6, cy);
            g2.dispose();
        }
    }
}
