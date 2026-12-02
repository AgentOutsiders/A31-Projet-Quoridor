package quoridor.view;

import java.awt.*;

/* All the colors of one theme, named by their role in the interface, and its background picture */
public class Palette {

    /* Name shown in the settings screen */
    private final String m_name;

    /* Background of the pages */
    private final Color m_page;

    /* Board: outer frame, inner board and cells */
    private final Color m_frame;
    private final Color m_board;
    private final Color m_cell;

    /* Main text, and text on the dark buttons */
    private final Color m_text;
    private final Color m_textOnButton;

    /* Selected buttons and main action, with their hover color */
    private final Color m_accent;
    private final Color m_accentHover;

    /* Other action buttons, with their hover color */
    private final Color m_action;
    private final Color m_actionHover;

    /* Toggle buttons: not selected, disabled, and text when disabled */
    private final Color m_unselected;
    private final Color m_disabled;
    private final Color m_disabledText;

    /* Background picture of some pages, or null if the theme has none */
    private final Image m_backgroundImage;

    public Palette(String name, Color page, Color frame, Color board, Color cell, Color text, Color textOnButton, Color accent, Color accentHover, Color action, Color actionHover, Color unselected, Color disabled, Color disabledText, Image backgroundImage) {
        m_name = name;
        m_page = page;
        m_frame = frame;
        m_board = board;
        m_cell = cell;
        m_text = text;
        m_textOnButton = textOnButton;
        m_accent = accent;
        m_accentHover = accentHover;
        m_action = action;
        m_actionHover = actionHover;
        m_unselected = unselected;
        m_disabled = disabled;
        m_disabledText = disabledText;
        m_backgroundImage = backgroundImage;
    }

    public String getName() { return m_name; }
    public Color getPage() { return m_page; }
    public Color getFrame() { return m_frame; }
    public Color getBoard() { return m_board; }
    public Color getCell() { return m_cell; }
    public Color getText() { return m_text; }
    public Color getTextOnButton() { return m_textOnButton; }
    public Color getAccent() { return m_accent; }
    public Color getAccentHover() { return m_accentHover; }
    public Color getAction() { return m_action; }
    public Color getActionHover() { return m_actionHover; }
    public Color getUnselected() { return m_unselected; }
    public Color getDisabled() { return m_disabled; }
    public Color getDisabledText() { return m_disabledText; }
    public Image getBackgroundImage() { return m_backgroundImage; }
}