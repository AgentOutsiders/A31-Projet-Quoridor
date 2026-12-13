package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.model.Game;
import quoridor.model.GameMode;
import quoridor.model.GameObserver;
import quoridor.model.board.Position;
import quoridor.model.board.Wall;
import quoridor.model.players.Player;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;
import quoridor.view.components.BoardPanel;
import quoridor.view.components.PlayerInfoPanel;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/* Game screen: in classic mode, the board is in the middle with one player panel in each corner.
   In Pacman mode, the player panels are in a row above the board. */
public class GamePanel extends BackgroundPanel implements GameObserver {

    /* Margin around the player panels */
    private static final int MARGIN = 15;

    /* The three arrays that give the corner of each player */
    private static final int[] CORNER_COLS = {0, 2, 0, 2};
    private static final int[] CORNER_ROWS = {0, 0, 1, 1};
    private static final int[] CORNER_ANCHORS = {GridBagConstraints.NORTHWEST, GridBagConstraints.NORTHEAST, GridBagConstraints.SOUTHWEST, GridBagConstraints.SOUTHEAST};

    /* The row of player panels above the board, only in Pacman mode */
    private JPanel m_rowPanel;

    /* The controller, to send the player's clicks */
    private GameController m_controller;

    /* The current game, given when the player starts a game */
    private Game m_game;

    /* The board drawn in the middle of the page */
    private BoardPanel m_boardPanel;

    /* One panel per player, kept to refresh them after each move */
    private List<PlayerInfoPanel> m_playerInfoPanels;

    public GamePanel(GameController controller) {
        m_controller = controller;
        m_playerInfoPanels = new ArrayList<>();

        setLayout(new GridBagLayout());
        applyTheme();

        m_boardPanel = new BoardPanel(m_controller);
    }

    /* Applies the colors of the current theme to the page */
    public void applyTheme() {
        setBackground(Theme.getCurrent().getPage());
        repaint();
    }

    /* To give the game to the page after its creation */
    public void setGame(Game game) {
        m_game = game;

        /* The board needs the game to draw it */
        m_boardPanel.setGame(game);

        remove(m_boardPanel);
        add(m_boardPanel, getBoardConstraints());

        /* Remove the panels of the previous game */
        for (PlayerInfoPanel panel : m_playerInfoPanels) {
            remove(panel);
        }
        m_playerInfoPanels.clear();

        /* Remove the row of the previous game */
        if (m_rowPanel != null) {
            remove(m_rowPanel);
            m_rowPanel = null;
        }

        List<Player> players = m_game.getPlayers();

        if (m_game.getMode() == GameMode.PACMAN) {
            m_rowPanel = new JPanel(new GridLayout(1, 0, MARGIN, 0));
            m_rowPanel.setOpaque(false);

            for (int i = 0; i < players.size(); i++) {
                Player player = players.get(i);
                PlayerInfoPanel playerPanel = new PlayerInfoPanel(player, Theme.getPacmanPawnColor(i), game);
                m_rowPanel.add(playerPanel);
                m_playerInfoPanels.add(playerPanel);
            }

            add(m_rowPanel, getRowConstraints());
        } else {
            /* Create one panel per player and add it in its corner */
            for (int i = 0; i < players.size(); i++) {
                Player player = players.get(i);
                PlayerInfoPanel playerPanel = new PlayerInfoPanel(player, Theme.getPawnColor(i), game);
                m_playerInfoPanels.add(playerPanel);
                add(playerPanel, getCornerConstraints(i));
            }
        }

        /* The first player is highlighted from the start */
        refreshPlayerPanels();

        /* Ask Swing to compute the layout again and redraw */
        revalidate();
        repaint();
    }

    /* Called by the model after each valid move: we redraw the board and the player panels */
    @Override
    public void onBoardUpdated() {
        m_boardPanel.repaint();
        refreshPlayerPanels();
    }

    /* Called by the model when a player wins: the controller shows the end screen */
    @Override
    public void onGameOver(String winnerName) {
        m_controller.endGame(winnerName);
    }

    /* Only the panel of the player who moved is refreshed */
    @Override
    public void onPawnMoved(Player player, Position from, Position to) {
        if (player == m_game.getCurrentPlayer()) {
            getPlayerPanel(player).refresh(true);
        } else {
            getPlayerPanel(player).refresh(false);
        }
    }

    /* Only the panel of the player who placed the wall is refreshed */
    @Override
    public void onWallPlaced(Wall wall) {
        Player player = wall.getOwner();
        if (player == m_game.getCurrentPlayer()) {
            getPlayerPanel(player).refresh(true);
        } else {
            getPlayerPanel(player).refresh(false);
        }
    }

    /* The highlight goes from the previous player to the current one */
    @Override
    public void onTurnChanged(Player previous, Player current) {
        getPlayerPanel(previous).refresh(false);
        getPlayerPanel(current).refresh(true);
    }

    /* Updates the numbers of each player panel, and highlights the current player */
    private void refreshPlayerPanels() {
        List<Player> players = m_game.getPlayers();
        Player currentPlayer = m_game.getCurrentPlayer();

        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            m_playerInfoPanels.get(i).refresh(player == currentPlayer);
        }
    }

    /* Constraints that place the row of Pacman players at the top of the page */
    private GridBagConstraints getRowConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.gridheight = 1;
        constraints.weightx = 1;
        constraints.weighty = 0;
        constraints.anchor = GridBagConstraints.CENTER;
        constraints.insets = new Insets(MARGIN, MARGIN, MARGIN, MARGIN);

        return constraints;
    }

    /* Constraints that put a player panel in the corner number index */
    private GridBagConstraints getCornerConstraints(int index) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = CORNER_COLS[index];
        constraints.gridy = CORNER_ROWS[index];
        constraints.anchor = CORNER_ANCHORS[index];
        constraints.weightx = 1;
        constraints.weighty = 1;
        constraints.insets = new Insets(MARGIN, MARGIN, MARGIN, MARGIN);

        return constraints;
    }

    /* Constraints of the board: under the row in Pacman mode, in the middle column otherwise */
    private GridBagConstraints getBoardConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();

        if (m_game.getMode() == GameMode.PACMAN) {
            constraints.gridx = 0;
            constraints.gridy = 1;
            constraints.gridheight = 1;
        } else {
            constraints.gridx = 1;
            constraints.gridy = 0;
            constraints.gridheight = 2;
        }

        constraints.weightx = 0;
        constraints.anchor = GridBagConstraints.CENTER;

        return constraints;
    }

    /* The panels are created in the same order as the players */
    private PlayerInfoPanel getPlayerPanel(Player player) {
        int index = m_game.getPlayers().indexOf(player);
        return m_playerInfoPanels.get(index);
    }



}