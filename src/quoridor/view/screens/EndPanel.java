package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.model.Game;
import quoridor.model.GameMode;
import quoridor.model.players.Player;
import quoridor.model.players.PlayerRole;
import quoridor.view.Palette;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;
import quoridor.view.components.FramePanel;
import quoridor.view.components.PlayerInfoPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/* End screen: the winner, the results of the players, and the buttons to play again */
public class EndPanel extends BackgroundPanel {

    /* Space between the blocks of the results */
    private static final int GAP = 16;

    /* Fonts of the winner title, of the score titles and of the score lines */
    private static final Font WINNER_FONT = new Font("SansSerif", Font.BOLD, 36);
    private static final Font SCORE_TITLE_FONT = new Font("SansSerif", Font.BOLD, 28);
    private static final Font SCORE_LINE_FONT = new Font("SansSerif", Font.BOLD, 16);

    /* Navigation buttons */
    private JButton m_menuButton;
    private JButton m_restartButton;

    /* The winner title */
    private JLabel m_winnerLabel;

    /* The results in the middle of the page: filled again at each game, depending on the mode */
    private JPanel m_resultPanel;

    /* The controller, to go back to the menu or play again */
    private GameController m_controller;

    public EndPanel(GameController controller) {
        m_controller = controller;

        setLayout(new GridBagLayout());

        /* Winner title, in a wood frame */
        m_winnerLabel = new JLabel("Partie terminée");
        m_winnerLabel.setFont(WINNER_FONT);
        m_winnerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        FramePanel titleFrame = new FramePanel(new BorderLayout());
        titleFrame.add(m_winnerLabel, BorderLayout.CENTER);

        /* The results, filled by showResult */
        m_resultPanel = new JPanel();
        m_resultPanel.setOpaque(false);

        /* Action buttons: "Rejouer" has the accent color, "Menu" the normal action color */
        m_menuButton = createButton("Menu", false);
        m_restartButton = createButton("Rejouer", true);

        JPanel buttonRow = new JPanel(new GridLayout(1, 2, GAP, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(m_menuButton);
        buttonRow.add(m_restartButton);

        /* Vertical placement of the three main blocks */
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 32, 0);
        add(titleFrame, constraints);

        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 32, 0);
        add(m_resultPanel, constraints);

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

    /* Updates the end panel with the results of the game */
    public void showResult(Game game, String winnerName) {
        /* Nothing to show without a game */
        if (game == null) {
            return;
        }

        /* Remove the results of the previous game */
        m_resultPanel.removeAll();

        if (game.getMode() == GameMode.PACMAN) {
            showPacmanResult(game);
        } else {
            m_winnerLabel.setText("Victoire de " + winnerName + " !");
            showClassicResult(game);
        }

        /* The content changed: Swing must compute the layout again */
        revalidate();
        repaint();
    }

    /* Classic mode: one panel per player, in a grid of two columns */
    private void showClassicResult(Game game) {
        m_resultPanel.setLayout(new GridLayout(0, 2, GAP, GAP));

        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            m_resultPanel.add(new PlayerInfoPanel(players.get(i), Theme.getPawnColor(i), game));
        }
    }

    /* Pacman mode: the two scores on the first row, the four ghosts on the second row */
    private void showPacmanResult(Game game) {
        if (game.isPacmanWinner()) {
            m_winnerLabel.setText("Victoire de Pacman !");
        } else {
            m_winnerLabel.setText("Victoire des fantômes !");
        }

        m_resultPanel.setLayout(new BorderLayout(0, GAP));

        JPanel scoreRow = new JPanel(new GridLayout(1, 2, GAP, 0));
        scoreRow.setOpaque(false);

        JPanel ghostRow = new JPanel(new GridLayout(1, 0, GAP, 0));
        ghostRow.setOpaque(false);

        /* Pacman gets a score frame, each ghost gets its player panel */
        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            if (player.getRole() == PlayerRole.PACMAN) {
                JPanel pacmanLines = createLinesPanel();
                pacmanLines.add(createScoreLine("Pac-gommes mangées : " + game.getEatenPacGums() + " / " + game.getTotalPacGums()));
                pacmanLines.add(createScoreLine("Déplacements : " + player.getMoveCount()));
                scoreRow.add(createScoreFrame("Pacman", pacmanLines));
            } else {
                ghostRow.add(new PlayerInfoPanel(player, Theme.getPacmanPawnColor(i), game));
            }
        }

        /* One common score for the four ghosts */
        JPanel ghostLines = createLinesPanel();
        ghostLines.add(createScoreLine("Ont mangé Pacman : " + game.getTimesPacmanEaten() + " fois"));
        scoreRow.add(createScoreFrame("Fantômes", ghostLines));

        m_resultPanel.add(scoreRow, BorderLayout.NORTH);
        m_resultPanel.add(ghostRow, BorderLayout.CENTER);
    }

    /* Creates a wood frame with a title on top and the score lines under it */
    private FramePanel createScoreFrame(String title, JPanel lines) {
        FramePanel frame = new FramePanel(new BorderLayout(0, 8));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(SCORE_TITLE_FONT);
        titleLabel.setForeground(Theme.getCurrent().getText());

        frame.add(titleLabel, BorderLayout.NORTH);
        frame.add(lines, BorderLayout.CENTER);
        return frame;
    }

    /* Creates a transparent panel where the score lines are added one under the other */
    private JPanel createLinesPanel() {
        JPanel lines = new JPanel(new GridLayout(0, 1, 0, 4));
        lines.setOpaque(false);
        return lines;
    }

    /* Creates a centered line of score, the color is read once because the results are created again at each game */
    private JLabel createScoreLine(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(SCORE_LINE_FONT);
        label.setForeground(Theme.getCurrent().getText());
        return label;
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
                } else {
                    button.setBackground(Theme.getCurrent().getActionHover());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (main) {
                    button.setBackground(Theme.getCurrent().getAccent());
                } else {
                    button.setBackground(Theme.getCurrent().getAction());
                }
            }
        });

        return button;
    }
}