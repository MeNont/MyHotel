
package hotel_reservation_system.util;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.function.Consumer;

public class UIComponents {

    public static final Color PRIMARY_COLOR = new Color(40, 128, 184);
    public static final Color HOVER_COLOR = new Color(50, 145, 205);

    public static final Font MAIN_FONT =
            new Font("Segoe UI", Font.BOLD, 16);

    public static final Font BOLD_FONT =
            new Font("Segoe UI", Font.BOLD, 28);

    private static final Font FIELD_TITLE_FONT =
            new Font("Segoe UI", Font.BOLD, 13);

    private static final Font FIELD_FONT =
            new Font("Segoe UI", Font.PLAIN, 13);

    private static final DateTimeFormatter DATE_FORMATTER =
        DateTimeFormatter.ofPattern("dd MMM yyyy", java.util.Locale.ENGLISH);


    // ==============================
    // SEARCH CRITERIA
    // ==============================

    public static class SearchCriteria {

        public final LocalDate checkIn;
        public final LocalDate checkOut;
        public final int guestCount;

        public SearchCriteria(
                LocalDate checkIn,
                LocalDate checkOut,
                int guestCount
        ) {
            this.checkIn = checkIn;
            this.checkOut = checkOut;
            this.guestCount = guestCount;
        }
    }


    // ==============================
    // MAIN CONTAINER
    // ==============================

    public static JPanel getMainHolder() {

        JPanel panel = new JPanel();

        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(
                BorderFactory.createEmptyBorder(32, 64, 32, 64)
        );

        return panel;
    }


    // ==============================
    // HEADER
    // ==============================

    public static JLabel getHeaderLabel(String text) {

        JLabel label = new JLabel(text);

        label.setFont(BOLD_FONT);
        label.setForeground(new Color(30, 30, 30));

        return label;
    }


    // ==============================
    // BUTTON
    // ==============================

    public static JButton getButton(String text) {

        JButton button = new JButton(text) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                if (getModel().isPressed()) {
                    g2.setColor(getBackground().darker());

                } else if (getModel().isRollover()) {
                    g2.setColor(HOVER_COLOR);

                } else {
                    g2.setColor(getBackground());
                }

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 40, 40
                );

                g2.dispose();

                super.paintComponent(g);
            }
        };

        button.setFont(MAIN_FONT);
        button.setBackground(PRIMARY_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(
                BorderFactory.createEmptyBorder(8, 28, 8, 28)
        );
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
        button.setContentAreaFilled(false);
        button.setOpaque(false);

        return button;
    }


    // ==============================
    // HERO BANNER
    // ==============================

    public static JPanel getHeroBanner(
            String imagePath,
            String title,
            String subtitle,
            int height
    ) {

        Image bannerImage = new ImageIcon(imagePath).getImage();

        JPanel bannerPanel = new JPanel(new GridBagLayout()) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BILINEAR
                );

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setClip(
                        new RoundRectangle2D.Float(
                                0, 0, getWidth(), getHeight(), 28, 28
                        )
                );

                if (bannerImage != null
                        && bannerImage.getWidth(null) > 0) {

                    int imgW = bannerImage.getWidth(null);
                    int imgH = bannerImage.getHeight(null);

                    int panelW = getWidth();
                    int panelH = getHeight();

                    double scale = Math.max(
                            (double) panelW / imgW,
                            (double) panelH / imgH
                    );

                    int drawW = (int) (imgW * scale);
                    int drawH = (int) (imgH * scale);

                    int x = (panelW - drawW) / 2;
                    int y = (panelH - drawH) / 2;

                    g2.drawImage(
                            bannerImage,
                            x, y,
                            drawW, drawH,
                            this
                    );
                }

                g2.setColor(new Color(0, 0, 0, 105));

                g2.fillRect(
                        0, 0, getWidth(), getHeight()
                );

                g2.dispose();
            }
        };

        JPanel textContainer = new JPanel();

        textContainer.setLayout(
                new BoxLayout(textContainer, BoxLayout.Y_AXIS)
        );

        textContainer.setOpaque(false);

        textContainer.setBorder(
                BorderFactory.createEmptyBorder(0, 0, 25, 0)
        );

        JLabel titleLabel = new JLabel(title);

        titleLabel.setFont(
                new Font("Segoe UI", Font.BOLD, 38)
        );

        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);

        subtitleLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 16)
        );

        subtitleLabel.setForeground(
                new Color(235, 235, 235)
        );

        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        textContainer.add(titleLabel);
        textContainer.add(
                Box.createRigidArea(new Dimension(0, 8))
        );
        textContainer.add(subtitleLabel);

        bannerPanel.add(textContainer);
        bannerPanel.setOpaque(false);

        return bannerPanel;
    }


    // ==============================
    // SEARCH BAR
    // ==============================

    public static JPanel getSearchBar(
            Consumer<SearchCriteria> onSearch
    ) {

        JPanel searchBar = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(new Color(0, 0, 0, 25));

                g2.fillRoundRect(
                        2, 4,
                        getWidth() - 4,
                        getHeight() - 4,
                        76, 76
                );

                g2.setColor(Color.WHITE);

                g2.fillRoundRect(
                        0, 0,
                        getWidth() - 2,
                        getHeight() - 4,
                        76, 76
                );

                g2.setColor(new Color(230, 230, 230));

                g2.drawRoundRect(
                        0, 0,
                        getWidth() - 2,
                        getHeight() - 4,
                        76, 76
                );

                g2.dispose();
            }
        };

        searchBar.setLayout(
                new BoxLayout(searchBar, BoxLayout.X_AXIS)
        );

        searchBar.setOpaque(false);

        searchBar.setBorder(
                BorderFactory.createEmptyBorder(12, 32, 16, 16)
        );


        // Check-in
        JTextField checkInField = createDateField();

        searchBar.add(
                createFieldPanel("Check-in", checkInField)
        );

        searchBar.add(createVerticalSeparator());


        // Check-out
        JTextField checkOutField = createDateField();

        searchBar.add(
                createFieldPanel("Check-out", checkOutField)
        );

        searchBar.add(createVerticalSeparator());


        // Guest count
        JTextField guestField = createSearchField("2");

        searchBar.add(
                createFieldPanel("Guests", guestField)
        );

        searchBar.add(
                Box.createRigidArea(new Dimension(12, 0))
        );


        // Search button
        JButton searchButton = createSearchButton();

        searchButton.addActionListener(e -> {

            try {

                // Check empty fields
                if (checkInField.getText().isBlank()
                        || checkOutField.getText().isBlank()
                        || guestField.getText().isBlank()
                        || checkInField.getText().equals("Add date")
                        || checkOutField.getText().equals("Add date")) {

                    throw new IllegalArgumentException(
                            "Please fill in all search fields."
                    );
                }


                // Parse dates
                LocalDate checkIn = LocalDate.parse(
                        checkInField.getText(),
                        DATE_FORMATTER
                );

                LocalDate checkOut = LocalDate.parse(
                        checkOutField.getText(),
                        DATE_FORMATTER
                );


                // Parse guest count
                int guestCount = Integer.parseInt(
                        guestField.getText().trim()
                );


                // Validate check-in
                if (checkIn.isBefore(LocalDate.now())) {

                    throw new IllegalArgumentException(
                            "Check-in date cannot be in the past."
                    );
                }


                // Validate check-out
                if (!checkOut.isAfter(checkIn)) {

                    throw new IllegalArgumentException(
                            "Check-out must be after check-in."
                    );
                }


                // Validate guests
                if (guestCount < 1 || guestCount > 9) {

                    throw new IllegalArgumentException(
                            "Guest count must be between 1 and 9."
                    );
                }


                // Send search criteria
                onSearch.accept(
                        new SearchCriteria(
                                checkIn,
                                checkOut,
                                guestCount
                        )
                );

            } catch (DateTimeParseException ex) {

                showValidationMessage(
                        searchBar,
                        "Please select valid dates."
                );

            } catch (NumberFormatException ex) {

                showValidationMessage(
                        searchBar,
                        "Guest count must be a number."
                );

            } catch (IllegalArgumentException ex) {

                showValidationMessage(
                        searchBar,
                        ex.getMessage()
                );
            }
        });

        searchBar.add(searchButton);

        return searchBar;
    }


    // ==============================
    // FIELD PANEL
    // ==============================

    private static JPanel createFieldPanel(
            String title,
            JTextField field
    ) {

        JPanel panel = new JPanel();

        panel.setLayout(
                new BoxLayout(panel, BoxLayout.Y_AXIS)
        );

        panel.setOpaque(false);

        JLabel label = new JLabel(title);

        label.setFont(FIELD_TITLE_FONT);
        label.setForeground(new Color(30, 30, 30));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);

        panel.add(
                Box.createRigidArea(new Dimension(0, 2))
        );

        panel.add(field);

        return panel;
    }


    // ==============================
    // DATE FIELD
    // ==============================

    private static JTextField createDateField() {

        JTextField dateField = new JTextField("Add date");

        dateField.setFont(FIELD_FONT);
        dateField.setForeground(new Color(150, 150, 150));
        dateField.setBorder(null);
        dateField.setOpaque(false);
        dateField.setEditable(false);

        dateField.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );


        DatePickerPopup datePicker =
                new DatePickerPopup(dateField);


        dateField.addMouseListener(
                new java.awt.event.MouseAdapter() {

                    @Override
                    public void mousePressed(
                            java.awt.event.MouseEvent e
                    ) {

                        datePicker.show(
                                dateField,
                                0,
                                dateField.getHeight() + 8
                        );
                    }
                }
        );

        return dateField;
    }


    // ==============================
    // GUEST FIELD
    // ==============================

    private static JTextField createSearchField(String value) {

        JTextField field = new JTextField(value);

        field.setFont(FIELD_FONT);
        field.setForeground(new Color(40, 40, 40));
        field.setBorder(null);
        field.setOpaque(false);

        return field;
    }


    // ==============================
    // VERTICAL SEPARATOR
    // ==============================

    private static Component createVerticalSeparator() {

        JPanel sepWrapper = new JPanel(new BorderLayout());

        sepWrapper.setOpaque(false);

        sepWrapper.setBorder(
                BorderFactory.createEmptyBorder(4, 14, 4, 14)
        );

        sepWrapper.setMaximumSize(
                new Dimension(29, 44)
        );

        JSeparator separator =
                new JSeparator(SwingConstants.VERTICAL);

        separator.setForeground(
                new Color(225, 225, 225)
        );

        sepWrapper.add(
                separator,
                BorderLayout.CENTER
        );

        return sepWrapper;
    }


    // ==============================
    // SEARCH BUTTON
    // ==============================

    private static JButton createSearchButton() {

        JButton button = new JButton() {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON
                );

                if (getModel().isPressed()) {

                    g2.setColor(PRIMARY_COLOR.darker());

                } else if (getModel().isRollover()) {

                    g2.setColor(HOVER_COLOR);

                } else {

                    g2.setColor(PRIMARY_COLOR);
                }

                g2.fillOval(
                        0, 0,
                        getWidth(),
                        getHeight()
                );

                g2.setColor(Color.WHITE);

                g2.setStroke(
                        new BasicStroke(
                                2.2f,
                                BasicStroke.CAP_ROUND,
                                BasicStroke.JOIN_ROUND
                        )
                );

                int cx = getWidth() / 2;
                int cy = getHeight() / 2;

                g2.drawLine(
                        cx - 6, cy,
                        cx + 6, cy
                );

                g2.drawLine(
                        cx + 1, cy - 5,
                        cx + 6, cy
                );

                g2.drawLine(
                        cx + 1, cy + 5,
                        cx + 6, cy
                );

                g2.dispose();
            }
        };

        button.setPreferredSize(
                new Dimension(48, 48)
        );

        button.setMinimumSize(
                new Dimension(48, 48)
        );

        button.setMaximumSize(
                new Dimension(48, 48)
        );

        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }


    // ==============================
    // VALIDATION MESSAGE
    // ==============================

    private static void showValidationMessage(
            Component parent,
            String message
    ) {

        JOptionPane.showMessageDialog(
                parent,
                message,
                "Invalid Search",
                JOptionPane.WARNING_MESSAGE
        );
    }
}
