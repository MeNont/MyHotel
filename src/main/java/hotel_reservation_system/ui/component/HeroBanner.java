package hotel_reservation_system.ui.component;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class HeroBanner extends JPanel {

    private final Image bannerImage;

    public HeroBanner(String imagePath, String title, String subtitle) {
        super(new GridBagLayout());
        bannerImage = new ImageIcon(imagePath).getImage();
        setOpaque(false);
        add(createTextContainer(title, subtitle));
    }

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
        g2.setClip(new RoundRectangle2D.Float(
                0, 0, getWidth(), getHeight(), 28, 28
        ));

        if (bannerImage != null && bannerImage.getWidth(null) > 0) {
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

            g2.drawImage(bannerImage, x, y, drawW, drawH, this);
        }

        g2.setColor(new Color(0, 0, 0, 105));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }

    private JPanel createTextContainer(String title, String subtitle) {
        JPanel textContainer = new JPanel();
        textContainer.setLayout(new BoxLayout(textContainer, BoxLayout.Y_AXIS));
        textContainer.setOpaque(false);
        textContainer.setBorder(BorderFactory.createEmptyBorder(0, 0, 25, 0));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 38));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(235, 235, 235));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        textContainer.add(titleLabel);
        textContainer.add(Box.createRigidArea(new Dimension(0, 8)));
        textContainer.add(subtitleLabel);
        return textContainer;
    }
}
