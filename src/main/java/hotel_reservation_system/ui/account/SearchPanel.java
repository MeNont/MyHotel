package hotel_reservation_system.ui.account;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

import hotel_reservation_system.ui.ResultsPanel;
import hotel_reservation_system.ui.component.SearchBar;

public class SearchPanel extends JPanel {

    private final ResultsPanel resultsPanel = new ResultsPanel(true);

    public SearchPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel title = new JLabel("Search");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        SearchBar searchBar = new SearchBar(criteria -> resultsPanel.searchRooms(criteria, resultsPanel::reveal));
        searchBar.setPreferredSize(new Dimension(820, 76));
        searchBar.setMaximumSize(new Dimension(820, 76));

        JPanel searchHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        searchHolder.setOpaque(false);
        searchHolder.add(searchBar);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(searchHolder, BorderLayout.CENTER);

        resultsPanel.setVisible(true);
        add(top, BorderLayout.NORTH);
        add(resultsPanel, BorderLayout.CENTER);
    }
}
