package hotel_reservation_system.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import hotel_reservation_system.util.UITheme;

public class AccountFrame extends JFrame {

    public AccountFrame() {
        setTitle("Hotel Reservation System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 752));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(Color.WHITE);

        JPanel accountPanel = new JPanel(new GridBagLayout());
        accountPanel.setBackground(Color.WHITE);

        JLabel accountLabel = new JLabel("Account");
        accountLabel.setFont(UITheme.BOLD_FONT);
        accountLabel.setForeground(new Color(30, 30, 30));
        accountPanel.add(accountLabel);

        add(accountPanel);
    }
}
