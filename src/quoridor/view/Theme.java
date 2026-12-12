package quoridor.view;

import java.awt.*;
import javax.imageio.ImageIO;

/* Colors of the application: the pawns, and the current theme of the interface */
public class Theme {

    /* Colors of the pawns, the same in every theme */
    private static final Color[] PAWN_COLORS = new Color[] {
            new Color(0x46, 0x86, 0xC3),
            new Color(0xD0, 0x2D, 0x2B),
            new Color(0x6B, 0xCC, 0x4A),
            new Color(0xFE, 0xC5, 0x1B),
    };

    /* Colors of the pawns in Pacman mode, in the order of the players */
    private static final Color[] PACMAN_PAWN_COLORS = new Color[] {
            new Color(247, 197, 0),
            new Color(246, 0, 50),
            new Color(51, 147, 246),
            new Color(247, 99, 0),
            new Color(247, 49, 151),
    };

    /* Pictures of the Pacman mode, in the order of the players */
    private static final Image[] PACMAN_PAWN_IMAGES = {
            loadImage("/images/pacman.png"),
            loadImage("/images/blinky.png"),
            loadImage("/images/inky.png"),
            loadImage("/images/pinky.png"),
            loadImage("/images/clyde.png")
    };

    /* Color of the pac-gums, strong enough to be seen on the cells of every theme */
    private static final Color PAC_GUM_COLOR = new Color(0xEE, 0x6F, 0x6F);

    /* Wood theme: the colors used since the beginning */
    public static final Palette WOOD = new Palette(
            "Bois",
            new Color(0xEF, 0xE4, 0xD2),   /* page */
            new Color(0x8A, 0x5A, 0x33),   /* frame */
            new Color(0xA9, 0x71, 0x3F),   /* board */
            new Color(0xD9, 0xB2, 0x87),   /* cell */
            new Color(0x3B, 0x2A, 0x1A),   /* text */
            new Color(0xFB, 0xF6, 0xEE),   /* text on button */
            new Color(0x8B, 0x3A, 0x2B),   /* accent */
            new Color(0xA5, 0x47, 0x34),   /* accent hover */
            new Color(0x3B, 0x2A, 0x1A),   /* action */
            new Color(0x5A, 0x41, 0x30),   /* action hover */
            new Color(0xFB, 0xF6, 0xEE),   /* unselected */
            new Color(0xE2, 0xD6, 0xC3),   /* disabled */
            new Color(0xB0, 0xA0, 0x8A),   /* disabled text */
            loadImage("/images/wood_background.jpeg")
    );

    /* Retro night theme: deep purple like an old arcade room, neon pink accent */
    public static final Palette RETRO_NIGHT = new Palette(
            "Nuit rétro",
            new Color(0x1A, 0x0F, 0x2E),   /* page */
            new Color(0x0D, 0x06, 0x18),   /* frame */
            new Color(0x2E, 0x1A, 0x4F),   /* board */
            new Color(0x4A, 0x2C, 0x7A),   /* cell */
            new Color(0xF5, 0xE9, 0xFF),   /* text */
            new Color(0xF5, 0xE9, 0xFF),   /* text on button */
            new Color(0xFF, 0x4F, 0xA3),   /* accent */
            new Color(0xFF, 0x77, 0xBC),   /* accent hover */
            new Color(0x0D, 0x06, 0x18),   /* action */
            new Color(0x3A, 0x21, 0x60),   /* action hover */
            new Color(0x2E, 0x1A, 0x4F),   /* unselected */
            new Color(0x23, 0x14, 0x3D),   /* disabled */
            new Color(0x7A, 0x62, 0xA0),   /* disabled text */
            loadImage("/images/retro_background.jpeg")
    );

    /* Glacier theme: snow white corridors and icy blue cells, steel blue frame like the fir trees in the fog */
    public static final Palette GLACIER = new Palette(
            "Glacier",
            new Color(0xE6, 0xF0, 0xF8),   /* page */
            new Color(0x3E, 0x5F, 0x82),   /* frame */
            new Color(0xF4, 0xF8, 0xFC),   /* board */
            new Color(0xC4, 0xD9, 0xEB),   /* cell */
            new Color(0x14, 0x26, 0x3D),   /* text */
            new Color(0xF7, 0xFB, 0xFF),   /* text on button */
            new Color(0x2A, 0x6F, 0xA8),   /* accent */
            new Color(0x3D, 0x85, 0xC0),   /* accent hover */
            new Color(0x2C, 0x4A, 0x6B),   /* action */
            new Color(0x3E, 0x5F, 0x82),   /* action hover */
            new Color(0xF7, 0xFB, 0xFF),   /* unselected */
            new Color(0xDC, 0xE6, 0xEF),   /* disabled */
            new Color(0x8F, 0xA3, 0xB8),   /* disabled text */
            loadImage("/images/ice_background.png")
    );

    /* All the themes, in the order of the settings screen */
    private static final Palette[] PALETTES = { WOOD, RETRO_NIGHT, GLACIER };

    /* The theme used by the interface right now */
    private static Palette m_current = WOOD;

    public static Palette getCurrent() { return m_current; }
    public static Palette[] getPalettes() { return PALETTES; }

    /* Color of the pawn of the player number index */
    public static Color getPawnColor(int index) {
        if (index >= 0 && index < PAWN_COLORS.length) {
            return PAWN_COLORS[index];
        }
        return Color.BLACK;
    }

    /* Color of the pawn of the player number index in Pacman mode, or black */
    public static Color getPacmanPawnColor(int index) {
        if (index >= 0 && index < PACMAN_PAWN_COLORS.length) {
            return PACMAN_PAWN_COLORS[index];
        }
        return Color.BLACK;
    }

    /* Picture of the pawn of the player number index in Pacman mode, or null */
    public static Image getPacmanPawnImage(int index) {
        if (index >= 0 && index < PACMAN_PAWN_IMAGES.length) {
            return PACMAN_PAWN_IMAGES[index];
        }
        return null;
    }

    /* Color of the pac-gums */
    public static Color getPacGumColor() {
        return PAC_GUM_COLOR;
    }

    /* Changes the theme: the pages must then be told to apply it */
    public static void setCurrent(Palette palette) {
        if (palette != null) {
            m_current = palette;
        }
    }

    /* Loads a picture from the resources, or returns null if it cannot be found */
    private static Image loadImage(String path) {
        try {
            return ImageIO.read(Theme.class.getResource(path));
        }
        catch (Exception e) {
            System.err.println("Cannot load the picture " + path);
            return null;
        }
    }
}