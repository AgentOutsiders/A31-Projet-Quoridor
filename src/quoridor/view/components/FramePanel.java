package quoridor.view.components;

import quoridor.view.Palette;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

/* A panel with a rounded wooden frame, drawn with the colors of the current theme */
public class FramePanel extends JPanel {

    /* Thickness of the frame and space between the frame and the content, in pixels */
    private static final int FRAME_THICKNESS = 8;
    private static final int PADDING = 20;

    /* Size of the rounded corners */
    private static final int ARC = 24;

    public FramePanel(LayoutManager layout) {
        super(layout);

        /* The frame is drawn by hand, so Swing must not paint a square background */
        setOpaque(false);

        /* Empty border: keeps the content inside the frame */
        int inset = FRAME_THICKNESS + PADDING;
        setBorder(BorderFactory.createEmptyBorder(inset, inset, inset, inset));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        /* The colors are read at each drawing, so they follow the theme */
        Palette palette = Theme.getCurrent();

        /* Two rounded rectangles: the dark frame, then the light inside */
        g2.setColor(palette.getFrame());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);

        g2.setColor(palette.getCell());
        g2.fillRoundRect(FRAME_THICKNESS, FRAME_THICKNESS, getWidth() - 2 * FRAME_THICKNESS,
                getHeight() - 2 * FRAME_THICKNESS, ARC / 2, ARC / 2);

        g2.dispose();
    }
}