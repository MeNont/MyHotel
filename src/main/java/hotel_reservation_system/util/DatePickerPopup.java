package hotel_reservation_system.util;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DatePickerPopup extends JPopupMenu {
    private YearMonth currentMonth;
    private LocalDate selectedDate;
    private final JLabel monthLabel;
    private final JPanel daysGrid;
    private final JTextField targetField;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    public DatePickerPopup(JTextField targetField) {
        this.targetField = targetField;
        this.currentMonth = YearMonth.now();

        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)
        ));

        JPanel container = new JPanel(new BorderLayout(0, 10));
        container.setBackground(Color.WHITE);
        container.setPreferredSize(new Dimension(260, 250));

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);

        JButton prevBtn = createNavButton("<");
        JButton nextBtn = createNavButton(">");
        monthLabel = new JLabel("", SwingConstants.CENTER);
        monthLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        monthLabel.setForeground(new Color(30, 30, 30));

        prevBtn.addActionListener(e -> {
            currentMonth = currentMonth.minusMonths(1);
            updateCalendar();
        });
        nextBtn.addActionListener(e -> {
            currentMonth = currentMonth.plusMonths(1);
            updateCalendar();
        });

        header.add(prevBtn, BorderLayout.WEST);
        header.add(monthLabel, BorderLayout.CENTER);
        header.add(nextBtn, BorderLayout.EAST);

        daysGrid = new JPanel(new GridLayout(0, 7, 4, 4));
        daysGrid.setBackground(Color.WHITE);

        container.add(header, BorderLayout.NORTH);
        container.add(daysGrid, BorderLayout.CENTER);
        add(container);

        updateCalendar();
    }

    private void updateCalendar() {
        daysGrid.removeAll();
        monthLabel.setText(currentMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)));

        String[] weekDays = {"Mo", "Tu", "We", "Th", "Fr", "Sa", "Su"};
        for (String day : weekDays) {
            JLabel lbl = new JLabel(day, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setForeground(new Color(140, 140, 140));
            daysGrid.add(lbl);
        }

        LocalDate firstOfMonth = currentMonth.atDay(1);
        int startOffset = firstOfMonth.getDayOfWeek().getValue() - 1; // Pazartesi = 0
        int daysInMonth = currentMonth.lengthOfMonth();
        LocalDate today = LocalDate.now();

        for (int i = 0; i < startOffset; i++) {
            daysGrid.add(new JLabel(""));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate date = currentMonth.atDay(day);
            JButton dayBtn = new JButton(String.valueOf(day));
            dayBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            dayBtn.setFocusPainted(false);
            dayBtn.setBorderPainted(false);
            dayBtn.setMargin(new Insets(0, 0, 0, 0));
            dayBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            if (date.isBefore(today)) {
                dayBtn.setEnabled(false);
                dayBtn.setBackground(Color.WHITE);
            } else if (date.equals(selectedDate)) {
                dayBtn.setBackground(UIComponents.PRIMARY_COLOR);
                dayBtn.setForeground(Color.WHITE);
            } else if (date.equals(today)) {
                dayBtn.setBackground(new Color(230, 242, 250));
                dayBtn.setForeground(UIComponents.PRIMARY_COLOR);
            } else {
                dayBtn.setBackground(Color.WHITE);
                dayBtn.setForeground(new Color(40, 40, 40));
            }

            dayBtn.addActionListener(e -> {
                selectedDate = date;
                targetField.setText(date.format(formatter));
                targetField.setForeground(new Color(30, 30, 30));
                setVisible(false);
            });

            daysGrid.add(dayBtn);
        }

        daysGrid.revalidate();
        daysGrid.repaint();
    }

    private JButton createNavButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setForeground(UIComponents.PRIMARY_COLOR);
        btn.setBackground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public LocalDate getSelectedDate() {
        return selectedDate;
    }

}
