package hotel_reservation_system.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;

import hotel_reservation_system.ui.component.HeroBanner;
import hotel_reservation_system.ui.component.LoginDialog;
import hotel_reservation_system.ui.component.RoundedButton;
import hotel_reservation_system.ui.component.SearchBar;
import hotel_reservation_system.util.UITheme;

public class MainFrame extends JFrame {

    private static final int HEADER_GAP = 24;
    private static final int RESULTS_GAP = 30;
    private static final int SLIDE_DURATION_MS = 450;

    private final JPanel stage;
    private final JPanel headerPanel;
    private final HeroSection heroSection;
    private final ResultsPanel resultsPanel;

    private float heroSlide;
    private boolean heroDocked;
    private boolean heroAnimating;

    public MainFrame() {
        setTitle("Hotel Reservation System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 752));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        getContentPane().setBackground(Color.WHITE);

        resultsPanel = new ResultsPanel();
        headerPanel = createHeader();

        String hotelImagePath =
                "/home/mertc/Projects/hotel_reservation/src/main/java/hotel_reservation_system/assets/hotel-background.png";
        HeroBanner bannerPanel = new HeroBanner(
                hotelImagePath,
                "Book your stay with us",
                "Find the best rooms and luxury suites"
        );
        SearchBar searchBar = new SearchBar(criteria ->
                resultsPanel.searchRooms(criteria, this::dockHero)
        );
        heroSection = new HeroSection(bannerPanel, searchBar);

        stage = new JPanel(null) {
            @Override
            public void doLayout() {
                layoutStage();
            }
        };
        stage.setBackground(Color.WHITE);
        stage.setBorder(BorderFactory.createEmptyBorder(32, 64, 32, 64));
        stage.add(headerPanel);
        stage.add(heroSection);
        stage.add(resultsPanel);
        add(stage);
    }

    private void dockHero() {
        if (heroDocked || heroAnimating) {
            return;
        }

        int heroHeight = heroSection.getPreferredSize().height;
        if (Math.abs(centeredHeroY(heroHeight) - dockedHeroY()) < 2) {
            finishHeroDock();
            return;
        }

        heroAnimating = true;
        long start = System.nanoTime();
        Timer timer = new Timer(16, null);
        timer.addActionListener(e -> {
            float t = (System.nanoTime() - start) / 1_000_000f / SLIDE_DURATION_MS;
            if (!stage.isDisplayable()) {
                timer.stop();
                heroAnimating = false;
                return;
            }
            if (t >= 1f) {
                timer.stop();
                finishHeroDock();
                return;
            }
            heroSlide = easeOutCubic(Math.min(t, 1f));
            stage.doLayout();
            stage.repaint();
        });
        timer.start();
    }

    private void finishHeroDock() {
        heroSlide = 1f;
        heroDocked = true;
        heroAnimating = false;
        resultsPanel.reveal();
        stage.invalidate();
        stage.validate();
        stage.repaint();
    }

    private void layoutStage() {
        if (stage.getHeight() <= 0) {
            return;
        }

        Insets insets = stage.getInsets();
        int width = Math.max(0, stage.getWidth() - insets.left - insets.right);
        int headerHeight = headerPanel.getPreferredSize().height;
        headerPanel.setBounds(insets.left, insets.top, width, headerHeight);

        int heroHeight = heroSection.getPreferredSize().height;
        int dockedY = dockedHeroY();
        int centeredY = centeredHeroY(heroHeight);
        int heroY = Math.round(centeredY + (dockedY - centeredY) * heroSlide);
        heroSection.setBounds(insets.left, heroY, width, heroHeight);

        if (!heroDocked) {
            return;
        }

        int resultsY = heroY + heroHeight + RESULTS_GAP;
        int resultsHeight = Math.max(0, stage.getHeight() - insets.bottom - resultsY);
        resultsPanel.setBounds(insets.left, resultsY, width, resultsHeight);
    }

    private int dockedHeroY() {
        Insets insets = stage.getInsets();
        return insets.top + headerPanel.getPreferredSize().height + HEADER_GAP;
    }

    private int centeredHeroY(int heroHeight) {
        int centeredY = (stage.getHeight() - heroHeight) / 2;
        return Math.max(centeredY, dockedHeroY());
    }

    private void openAccountScreen(String role) {
        AccountFrame accountFrame = new AccountFrame(role);
        accountFrame.setVisible(true);
        dispose();
    }

    private JPanel createHeader() {
        JPanel headerHolder = new JPanel(new BorderLayout());
        headerHolder.setOpaque(false);
        headerHolder.setBackground(Color.WHITE);

        JLabel appNameLabel = new JLabel("Hotel Reservation System");
        appNameLabel.setFont(UITheme.BOLD_FONT);
        appNameLabel.setForeground(new Color(30, 30, 30));

        RoundedButton loginButton = new RoundedButton("Login");
        loginButton.addActionListener(e -> LoginDialog.show(this, this::openAccountScreen));

        headerHolder.add(appNameLabel, BorderLayout.WEST);
        headerHolder.add(loginButton, BorderLayout.EAST);
        return headerHolder;
    }

    private static float easeOutCubic(float t) {
        float remaining = 1f - t;
        return 1f - remaining * remaining * remaining;
    }
}
