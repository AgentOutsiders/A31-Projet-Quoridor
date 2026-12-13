package quoridor.view.components;

import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/* A page with the background picture of the current theme, that fills the whole page */
public class BackgroundPanel extends JPanel {

    @Override
    protected void paintComponent(Graphics g) {
        /* Paints the background color first */
        super.paintComponent(g);

        Image image = Theme.getCurrent().getBackgroundImage();
        if (image == null) {
            return;
        }

        /* The picture is enlarged to cover the whole page without being stretched, and centered */
        int imageWidth = image.getWidth(null);
        int imageHeight = image.getHeight(null);
        double scale = Math.max((double) getWidth() / imageWidth, (double) getHeight() / imageHeight);

        int width = (int) (imageWidth * scale);
        int height = (int) (imageHeight * scale);
        int x = (getWidth() - width) / 2;
        int y = (getHeight() - height) / 2;

        g.drawImage(image, x, y, width, height, null);
    }

    /* Creates an action button with a hover effect, its colors come from the theme */
    protected JButton createButton(String text, int width) {
        JButton button = new JButton(text);

        button.setPreferredSize(new Dimension(width, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 18));

        /* To remove the default Swing style */
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        /* The cursor changes to a hand when you hover over it */
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        /* Hover effect: the colors are read when the mouse moves, so they follow the theme */
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Theme.getCurrent().getActionHover());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Theme.getCurrent().getAction());
            }
        });

        return button;
    }
}
