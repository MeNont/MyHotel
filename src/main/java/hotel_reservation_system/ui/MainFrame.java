package hotel_reservation_system.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import hotel_reservation_system.ui.component.HeroBanner;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.SearchBar;
import hotel_reservation_system.util.UITheme;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Hotel Reservation System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 752));
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        ResultsPanel resultsPanel = new ResultsPanel();
        String hotelImagePath =
                "/home/mertc/Projects/hotel_reservation/src/main/java/hotel_reservation_system/assets/hotel-background.png";

        HeroBanner bannerPanel = new HeroBanner(
                hotelImagePath,
                "Book your stay with us",
                "Find the best rooms and luxury suites"
        );
        SearchBar searchBar = new SearchBar(resultsPanel::searchRooms);
        HeroSection heroSection = new HeroSection(bannerPanel, searchBar);

        JPanel mainHolder = createMainHolder();
        mainHolder.add(createHeader());
        mainHolder.add(Box.createRigidArea(new Dimension(0, 24)));
        mainHolder.add(heroSection);
        mainHolder.add(Box.createRigidArea(new Dimension(0, 30)));
        mainHolder.add(resultsPanel);
        add(mainHolder);
    }

    private JPanel createMainHolder() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(32, 64, 32, 64));
        return panel;
    }

    private JPanel createHeader() {
        JPanel headerHolder = new JPanel(new BorderLayout());
        headerHolder.setOpaque(false);
        headerHolder.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        headerHolder.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appNameLabel = new JLabel("Hotel Reservation System");
        appNameLabel.setFont(UITheme.BOLD_FONT);
        appNameLabel.setForeground(new Color(30, 30, 30));

        headerHolder.add(appNameLabel, BorderLayout.WEST);
        headerHolder.add(new RoundedButton("Login"), BorderLayout.EAST);
        return headerHolder;
    }
}
