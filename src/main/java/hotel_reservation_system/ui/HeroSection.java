package hotel_reservation_system.ui;

import java.awt.Component;
import java.awt.Dimension;

import javax.swing.JPanel;

public class HeroSection extends JPanel {

    private static final int BANNER_HEIGHT = 300;
    private static final int SEARCH_HEIGHT = 76;
    private static final int SECTION_HEIGHT = 338;

    private final JPanel bannerPanel;
    private final JPanel searchBar;

    public HeroSection(JPanel bannerPanel, JPanel searchBar) {
        super(null);
        this.bannerPanel = bannerPanel;
        this.searchBar = searchBar;
        setOpaque(false);
        setAlignmentX(Component.CENTER_ALIGNMENT);
        add(searchBar);
        add(bannerPanel);
    }

    @Override
    public void doLayout() {
        int width = getWidth();
        int searchWidth = Math.min(820, width - 60);

        bannerPanel.setBounds(0, 0, width, BANNER_HEIGHT);

        int searchX = (width - searchWidth) / 2;
        int searchY = BANNER_HEIGHT - (SEARCH_HEIGHT / 2);
        searchBar.setBounds(searchX, searchY, searchWidth, SEARCH_HEIGHT);
    }

    @Override
    public Dimension getPreferredSize() {
        int parentWidth = getParent() != null
                ? getParent().getWidth()
                : 1000;
        int availableWidth = Math.max(200, parentWidth - 128);
        return new Dimension(availableWidth, SECTION_HEIGHT);
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }
}
