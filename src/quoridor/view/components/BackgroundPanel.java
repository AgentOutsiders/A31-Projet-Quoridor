package quoridor.view.components;

import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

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
}