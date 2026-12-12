package quoridor.view.components;

import quoridor.model.Game;
import quoridor.model.GameMode;
import quoridor.model.players.Player;
import quoridor.model.players.PlayerRole;
import quoridor.view.Palette;
import quoridor.view.Theme;

import javax.swing.*;
import java.awt.*;

/* Shows one player's information in a rounded frame, with the colors of the current theme */
public class PlayerInfoPanel extends JPanel {

    /* Fonts of the title and of the information lines */
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 28);
    private static final Font INFO_FONT = new Font("SansSerif", Font.BOLD, 14);

    /* Thickness of the three layers, in pixels */
    private static final int FRAME_THICKNESS = 8;
    private static final int HIGHLIGHT_THICKNESS = 3;
    private static final int PADDING = 10;

    /* Size of the rounded corners */
    private static final int ARC = 24;

    /* The name of the player and the lines of information */
    private JLabel m_playerName;
    private JLabel m_remainingWalls;
    private JLabel m_placedWalls;
    private JLabel m_numberOfMoves;
    private JLabel m_eatenPacGums;
    private JLabel m_pacmanLives;

    /* The color of the pawn, for the dot and the highlight */
    private Color m_playerColor;

    /* The player shown by this panel */
    private Player m_player;

    /* The current game, to know the mode and the Pacman numbers */
    private Game m_game;

    /* True when it is the turn of this player */
    private boolean m_active;

    public PlayerInfoPanel(Player player, Color playerColor, Game game) {
        m_player = player;
        m_playerColor = playerColor;
        m_game = game;

        setLayout(new BorderLayout());

        /* The frame is drawn by hand, so Swing must not paint a square background */
        setOpaque(false);

        /* Empty border: keeps the text inside the frame */
        int inset = FRAME_THICKNESS + HIGHLIGHT_THICKNESS + PADDING;
        setBorder(BorderFactory.createEmptyBorder(inset, inset, inset, inset));

        /* The texts of the information lines are written by refresh */
        m_playerName = createTitleLabel(player.getName());
        m_remainingWalls = createInfoLabel("");
        m_placedWalls = createInfoLabel("");
        m_numberOfMoves = createInfoLabel("");

        if (m_game.getMode() == GameMode.PACMAN) {
            m_pacmanLives = createInfoLabel("");
            m_eatenPacGums = createInfoLabel("");
        }

        /* Name and pawn color side by side */
        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        header.setOpaque(false);
        header.add(m_playerName);
        header.add(new ColorDot(m_playerColor));

        /* The lines of information, one under the other: three in classic mode,
           three for Pacman and one for a ghost in Pacman mode */
        JPanel infoContainer = new JPanel(new GridLayout(0, 1));
        infoContainer.setOpaque(false);
        if (m_game.getMode() == GameMode.PACMAN) {
            if (m_player.getRole() == PlayerRole.PACMAN) {
                infoContainer.add(m_pacmanLives);
                infoContainer.add(m_eatenPacGums);
            }
            infoContainer.add(m_numberOfMoves);
        } else {
            infoContainer.add(m_remainingWalls);
            infoContainer.add(m_placedWalls);
            infoContainer.add(m_numberOfMoves);
        }


        add(header, BorderLayout.NORTH);
        add(infoContainer, BorderLayout.CENTER);

        refresh(false);
    }

    /* Updates the numbers and shows if it is the turn of this player */
    public void refresh(boolean active) {
        if (m_game.getMode() == GameMode.PACMAN) {
            m_pacmanLives.setText("Vies restantes : " + m_game.getPacmanLives());
            m_eatenPacGums.setText("Pac-gommes mangées : " + m_game.getEatenPacGums());
            m_numberOfMoves.setText("Déplacements : " + m_player.getMoveCount());
        } else {
            m_remainingWalls.setText("Murs restants : " + m_player.getRemainingWalls());
            m_placedWalls.setText("Murs posés : " + m_player.getPlacedWalls());
            m_numberOfMoves.setText("Déplacements : " + m_player.getMoveCount());
        }

        m_active = active;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        /* The colors are read at each drawing, so they follow the theme */
        Palette palette = Theme.getCurrent();

        /* The highlight has the background color when it is not the turn of this player */
        Color highlightColor;
        if (m_active) {
            highlightColor = m_playerColor;
        } else {
            highlightColor = palette.getCell();
        }

        /* Three rounded rectangles, from the outside to the inside */
        drawLayer(g2, palette.getFrame(), 0);
        drawLayer(g2, highlightColor, FRAME_THICKNESS);
        drawLayer(g2, palette.getCell(), FRAME_THICKNESS + HIGHLIGHT_THICKNESS);

        g2.dispose();
    }

    /* Fills a rounded rectangle that is inset pixels smaller than the panel on each side */
    private void drawLayer(Graphics2D g2, Color color, int inset) {
        int arc = Math.max(0, ARC - 2 * inset);
        g2.setColor(color);
        g2.fillRoundRect(inset, inset, getWidth() - 2 * inset, getHeight() - 2 * inset, arc, arc);
    }

    /* Creates a line of information and the colors are read once because the panels are created again at each game */
    private JLabel createInfoLabel(String text) {
        JLabel label = new JLabel(text);
        label.setOpaque(true);
        label.setBackground(Theme.getCurrent().getCell());
        label.setFont(INFO_FONT);
        label.setForeground(Theme.getCurrent().getText());
        return label;
    }

    /* Creates the title with the name of the player */
    private JLabel createTitleLabel(String text) {
        JLabel label = createInfoLabel(text);
        label.setFont(TITLE_FONT);
        return label;
    }
}