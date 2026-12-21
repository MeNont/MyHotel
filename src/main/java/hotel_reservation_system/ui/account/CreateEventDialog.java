package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.ScrollPaneConstants;
import javax.swing.Scrollable;

import hotel_reservation_system.database.EventDAO;
import hotel_reservation_system.model.EventAreaOption;
import hotel_reservation_system.ui.component.AlertDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.StyledDialog;

final class CreateEventDialog {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private CreateEventDialog() {
    }

    static void show(Component parent, Runnable onCreated) {
        JDialog dialog = StyledDialog.create(parent);
        dialog.setContentPane(new CreateEventCard(dialog, onCreated));
        StyledDialog.show(dialog, parent);
    }

    private static final class CreateEventCard extends JPanel {

        private final JComboBox<EventAreaOption> areaBox = new JComboBox<>();
        private final JTextField nationalIdField = StyledDialog.textField();
        private final JTextField nameField = StyledDialog.textField();
        private final JTextField surnameField = StyledDialog.textField();
        private final JTextField phoneField = StyledDialog.textField();
        private final JTextField emailField = StyledDialog.textField();
        private final JTextField guestCountField = StyledDialog.textField();
        private final JTextField startField = StyledDialog.textField();
        private final JTextField endField = StyledDialog.textField();
        private final JTextField descriptionField = StyledDialog.textField();

        private CreateEventCard(JDialog dialog, Runnable onCreated) {
            setOpaque(false);
            setLayout(new BorderLayout(0, 12));
            setBorder(BorderFactory.createEmptyBorder(22, 28, 24 + StyledDialog.SHADOW, 28 + StyledDialog.SHADOW));
            setDoubleBuffered(true);

            add(StyledDialog.header("Create Event", dialog::dispose), BorderLayout.NORTH);

            ScrollContent content = new ScrollContent();
            StyledDialog.fitCombo(areaBox);
            startField.setToolTipText("yyyy-MM-dd HH:mm");
            endField.setToolTipText("yyyy-MM-dd HH:mm");

            addField(content, "Area", areaBox);
            addField(content, "National ID", nationalIdField);
            addField(content, "Name", nameField);
            addField(content, "Surname", surnameField);
            addField(content, "Phone", phoneField);
            addField(content, "Email", emailField);
            addField(content, "Guests", guestCountField);
            addField(content, "Start", startField);
            addField(content, "End", endField);
            addField(content, "Description", descriptionField);

            RoundedButton createButton = new RoundedButton("Create Event");
            StyledDialog.sizeButton(createButton);
            createButton.addActionListener(e -> submit(dialog, onCreated));
            content.add(createButton);

            JScrollPane scrollPane = new JScrollPane(content);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.setOpaque(true);
            scrollPane.setBackground(Color.WHITE);
            scrollPane.setDoubleBuffered(true);
            scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
            scrollPane.getViewport().setOpaque(true);
            scrollPane.getViewport().setBackground(Color.WHITE);
            scrollPane.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            scrollPane.setPreferredSize(new Dimension(StyledDialog.CONTENT_WIDTH, 520));
            add(scrollPane, BorderLayout.CENTER);

            loadAreas();
            StyledDialog.lockCardWidth(this);
        }

        private void addField(JPanel content, String label, Component field) {
            content.add(StyledDialog.fieldLabel(label));
            content.add(Box.createRigidArea(new Dimension(0, 6)));
            content.add(field);
            content.add(Box.createRigidArea(new Dimension(0, 12)));
        }

        private void loadAreas() {
            try {
                areaBox.removeAllItems();
                List<EventAreaOption> areas = EventDAO.listAreas();
                for (EventAreaOption area : areas) {
                    areaBox.addItem(area);
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Create Event", e.getMessage(), new Color(184, 72, 64));
            }
        }

        private void submit(JDialog dialog, Runnable onCreated) {
            EventAreaOption area = (EventAreaOption) areaBox.getSelectedItem();
            if (area == null) {
                AlertDialog.show(this, "Create Event", "Select an event area.");
                return;
            }
            if (nationalIdField.getText().isBlank()
                    || nameField.getText().isBlank()
                    || surnameField.getText().isBlank()
                    || phoneField.getText().isBlank()) {
                AlertDialog.show(this, "Create Event", "Please fill in national ID, name, surname and phone.");
                return;
            }

            int guestCount;
            try {
                guestCount = Integer.parseInt(guestCountField.getText().trim());
            } catch (NumberFormatException e) {
                AlertDialog.show(this, "Create Event", "Guest count must be a number.");
                return;
            }
            if (guestCount <= 0) {
                AlertDialog.show(this, "Create Event", "Guest count must be greater than zero.");
                return;
            }

            LocalDateTime startTime;
            LocalDateTime endTime;
            try {
                startTime = LocalDateTime.parse(startField.getText().trim(), TIME_FORMAT);
                endTime = LocalDateTime.parse(endField.getText().trim(), TIME_FORMAT);
            } catch (DateTimeParseException e) {
                AlertDialog.show(this, "Create Event", "Use start and end as yyyy-MM-dd HH:mm.");
                return;
            }
            if (!endTime.isAfter(startTime)) {
                AlertDialog.show(this, "Create Event", "End time must be after start time.");
                return;
            }

            try {
                EventDAO.createBooking(
                        area.id(),
                        area.dailyPrice(),
                        nationalIdField.getText().trim(),
                        nameField.getText().trim(),
                        surnameField.getText().trim(),
                        phoneField.getText().trim(),
                        emailField.getText().trim(),
                        guestCount,
                        descriptionField.getText().trim(),
                        startTime,
                        endTime
                );
                dialog.dispose();
                if (onCreated != null) {
                    onCreated.run();
                }
            } catch (SQLException e) {
                AlertDialog.show(this, "Create Event", e.getMessage(), new Color(184, 72, 64));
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

    private static final class ScrollContent extends JPanel implements Scrollable {

        private ScrollContent() {
            setOpaque(true);
            setBackground(Color.WHITE);
            setDoubleBuffered(true);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 80;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
