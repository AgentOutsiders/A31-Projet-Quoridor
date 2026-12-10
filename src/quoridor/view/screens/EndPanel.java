package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.model.Game;
import quoridor.model.GameMode;
import quoridor.model.players.Player;
import quoridor.view.Palette;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;
import quoridor.view.components.PlayerInfoPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/* End screen: the winner, a summary of each player, and the buttons to play again */
public class EndPanel extends BackgroundPanel {

    /* Wood frame around the winner title */
    private static final int FRAME_THICKNESS = 8;
    private static final int FRAME_PADDING = 20;
    private static final int FRAME_ARC = 24;

    /* Navigation buttons */
    private JButton m_menuButton;
    private JButton m_restartButton;

    /* The winner title, and the grid of player panels */
    private JLabel m_winnerLabel;
    private JPanel m_playersGrid;

    /* The controller, to go back to the menu or play again */
    private GameController m_controller;

    public EndPanel(GameController controller) {
        m_controller = controller;

        setLayout(new GridBagLayout());

        /* Winner announcement label */
        m_winnerLabel = new JLabel("Partie terminée");
        m_winnerLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        m_winnerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        /* Grid for player summary panels */
        m_playersGrid = new JPanel(new GridLayout(0, 2, 16, 16));
        m_playersGrid.setOpaque(false);

        /* Action buttons: "Rejouer" has the accent color, "Menu" the normal action color */
        m_menuButton = createButton("Menu", false);
        m_restartButton = createButton("Rejouer", true);

        /* Button row layout */
        JPanel buttonRow = new JPanel(new GridLayout(1, 2, 16, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(m_menuButton);
        buttonRow.add(m_restartButton);

        /* Vertical placement of the three main blocks */
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 32, 0);
        add(createWoodFrame(m_winnerLabel), constraints);

        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 32, 0);
        add(m_playersGrid, constraints);

        constraints.gridy = 2;
        constraints.insets = new Insets(16, 0, 0, 0);
        add(buttonRow, constraints);

        /* Button actions */
        m_restartButton.addActionListener(e -> m_controller.startGame());
        m_menuButton.addActionListener(e -> m_controller.goHome());

        /* Colors of the current theme */
        applyTheme();
    }

    /* Applies the colors of the current theme to the page */
    public void applyTheme() {
        Palette palette = Theme.getCurrent();

        setBackground(palette.getPage());
        m_winnerLabel.setForeground(palette.getText());

        m_menuButton.setBackground(palette.getAction());
        m_menuButton.setForeground(palette.getTextOnButton());

        m_restartButton.setBackground(palette.getAccent());
        m_restartButton.setForeground(palette.getTextOnButton());

        repaint();
    }

    /* Creates a button with a hover effect: accent colors if main is true, action colors otherwise */
    private JButton createButton(String text, boolean main) {
        JButton button = new JButton(text);

        button.setPreferredSize(new Dimension(120, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 18));

        /* Remove default Swing focus and border styling */
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        /* Hand cursor on hover */
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        /* Hover effect: the colors are read when the mouse moves, so they follow the theme */
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (main) {
                    button.setBackground(Theme.getCurrent().getAccentHover());
                }
                else {
                    button.setBackground(Theme.getCurrent().getActionHover());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (main) {
                    button.setBackground(Theme.getCurrent().getAccent());
                }
                else {
                    button.setBackground(Theme.getCurrent().getAction());
                }
            }
        });

        return button;
    }

    /* Updates the end panel with the results of the game */
    public void showResult(Game game, String winnerName) {
        /* Nothing to show without a game */
        if (game == null) {
            return;
        }

        /* The title announces the winner */
        m_winnerLabel.setText("Victoire de " + winnerName + " !");

        /* Remove the panels of the previous game */
        m_playersGrid.removeAll();

        /* One panel per player */
        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            if(game.getMode() != GameMode.PACMAN) {
                PlayerInfoPanel playerPanel = new PlayerInfoPanel(player, Theme.getPawnColor(i), game);
                m_playersGrid.add(playerPanel);
            }
            else {
                PlayerInfoPanel playerPanel = new PlayerInfoPanel(player, Theme.getPacmanPawnColor(i), game);
                m_playersGrid.add(playerPanel);
            }
        }

        /* The content changed: Swing must compute the layout again */
        revalidate();
        repaint();
    }

    /* Creates a rounded wood frame around a component, like the player panels */
    private JPanel createWoodFrame(JComponent content) {
        JPanel frame = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                /* Dark outside, the colors are read at each drawing so they follow the theme */
                g2.setColor(Theme.getCurrent().getFrame());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), FRAME_ARC, FRAME_ARC);

                /* Light inside */
                int inner = FRAME_ARC - 2 * FRAME_THICKNESS;
                g2.setColor(Theme.getCurrent().getCell());
                g2.fillRoundRect(FRAME_THICKNESS, FRAME_THICKNESS,
                        getWidth() - 2 * FRAME_THICKNESS, getHeight() - 2 * FRAME_THICKNESS,
                        inner, inner);

                g2.dispose();
            }
        };

        /* The frame is drawn by hand, so Swing must not paint a square background */
        frame.setOpaque(false);

        /* Empty border: keeps the content inside the frame */
        int inset = FRAME_THICKNESS + FRAME_PADDING;
        frame.setBorder(BorderFactory.createEmptyBorder(inset, inset, inset, inset));

        frame.add(content, BorderLayout.CENTER);
        return frame;
    }
}