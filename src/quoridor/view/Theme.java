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

    public static final Color[] PACMAN_PAWN_COLORS = new Color[] {
            new Color(247, 197, 0),
            new Color(246, 0, 50),
            new Color(51, 147, 246),
            new Color(247, 99, 0),
            new Color(247, 49, 151),
    };

    public static final Color PASTEL_PINK = new Color(0xFF, 0xC1, 0xBA);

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

    /* Retro night theme: dark purple like an old arcade room, cream text, pink accent */
    public static final Palette RETRO_NIGHT = new Palette(
            "Nuit rétro",
            new Color(0x14, 0x12, 0x2B),   /* page */
            new Color(0x0A, 0x09, 0x18),   /* frame */
            new Color(0x25, 0x22, 0x4A),   /* board */
            new Color(0x3A, 0x36, 0x70),   /* cell */
            new Color(0xF2, 0xE9, 0xD8),   /* text */
            new Color(0xF2, 0xE9, 0xD8),   /* text on button */
            new Color(0xE0, 0x45, 0x7B),   /* accent */
            new Color(0xF2, 0x66, 0x9A),   /* accent hover */
            new Color(0x0A, 0x09, 0x18),   /* action */
            new Color(0x2A, 0x26, 0x50),   /* action hover */
            new Color(0x25, 0x22, 0x4A),   /* unselected */
            new Color(0x1E, 0x1C, 0x3A),   /* disabled */
            new Color(0x5E, 0x5A, 0x8A),   /* disabled text */
            loadImage("/images/retro_background.jpeg")
    );

    /* All the themes, in the order of the settings screen */
    private static final Palette[] PALETTES = { WOOD, RETRO_NIGHT };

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

    public static Color getPacmanPawnColor(int index) {
        if(index >= 0 && index < PACMAN_PAWN_COLORS.length) {
            return PACMAN_PAWN_COLORS[index];
        }
        return Color.BLACK;
    }

    public static Color getPacgumPawnColor(int index) {
        return PASTEL_PINK;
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