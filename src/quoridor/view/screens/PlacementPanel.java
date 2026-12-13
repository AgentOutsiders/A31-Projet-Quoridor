package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.model.Game;
import quoridor.model.GameObserver;
import quoridor.model.board.Wall;
import quoridor.model.players.Player;
import quoridor.view.Palette;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;
import quoridor.view.components.BoardPanel;
import quoridor.view.components.FramePanel;

import javax.swing.*;
import java.awt.*;

/* Placement page of the Pacman mode: the walls are placed before the game starts */
public class PlacementPanel extends BackgroundPanel implements GameObserver {

    /* Width of the action buttons of this page */
    private static final int BUTTON_WIDTH = 220;

    /* The board, to see and place the walls */
    private BoardPanel m_boardPanel;

    /* The controller, to send the player's choices */
    private GameController m_controller;

    /* The current game, given when the player starts a Pacman game */
    private Game m_game;

    /* The three buttons that choose how the walls are placed */
    private JButton m_fixedButton;
    private JButton m_randomButton;
    private JButton m_manualButton;

    /* Shows the number of placed walls */
    private JLabel m_wallCounter;

    /* Starts the game, enabled only when all the walls are placed */
    private JButton m_startButton;

    public PlacementPanel(GameController controller) {
        m_controller = controller;
        setLayout(new GridBagLayout());

        m_boardPanel = new BoardPanel(m_controller);
        m_boardPanel.setShowArrows(false);
        JPanel leftColumnPanel = createButtonColumn();

        GridBagConstraints mainConstraints = new GridBagConstraints();

        mainConstraints.gridx = 0;
        mainConstraints.gridy = 0;
        mainConstraints.weightx = 0.2;
        mainConstraints.weighty = 1.0;
        mainConstraints.insets = new Insets(20, 140, 20, 20);
        add(leftColumnPanel, mainConstraints);

        mainConstraints.gridx = 1;
        mainConstraints.weightx = 0.8;
        mainConstraints.insets = new Insets(20, 20, 20, 20);
        add(m_boardPanel, mainConstraints);

        applyTheme();
        /* Each button tells the controller, and only the manual placement shows the wall preview */
        m_fixedButton.addActionListener(e -> {
            m_boardPanel.setShowPlacementPreview(false);
            m_controller.onFixedWallsClicked();
        });
        m_randomButton.addActionListener(e -> {
            m_boardPanel.setShowPlacementPreview(false);
            m_controller.onRandomWallsClicked();
        });
        m_manualButton.addActionListener(e -> {
            m_boardPanel.setShowPlacementPreview(true);
            m_controller.onManualWallsClicked();
        });
        m_startButton.addActionListener(e -> m_controller.showGameScreen());
    }

    /* Applies the colors of the current theme to the page */
    public void applyTheme() {
        Palette palette = Theme.getCurrent();
        setBackground(palette.getPage());

        m_fixedButton.setBackground(palette.getAction());
        m_fixedButton.setForeground(palette.getTextOnButton());

        m_randomButton.setBackground(palette.getAction());
        m_randomButton.setForeground(palette.getTextOnButton());

        m_manualButton.setBackground(palette.getAction());
        m_manualButton.setForeground(palette.getTextOnButton());

        m_startButton.setBackground(palette.getAction());
        m_startButton.setForeground(palette.getTextOnButton());

        m_wallCounter.setForeground(palette.getText());

        m_boardPanel.updateBackground();
        repaint();
    }

    /* To give the game to the page after its creation */
    public void setGame(Game game) {
        m_game = game;
        m_boardPanel.setGame(game);
        m_boardPanel.setShowPlacementPreview(false);
        updateWallCounter();
    }

    /* Called by the game when the walls change: the board is drawn again */
    @Override
    public void onBoardUpdated() {
        m_boardPanel.updateBackground();
        updateWallCounter();
    }

    /* Nothing to do: a game cannot end while the walls are being placed */
    @Override
    public void onGameOver(String winnerName) {
    }

    /* Nothing to do: pawns do not move during wall placement */
    @Override
    public void onPawnMoved(Player player) {
    }

    /* Nothing to do: the walls of the placement are announced with onBoardUpdated */
    @Override
    public void onWallPlaced(Wall wall) {
    }

    /* Nothing to do: turns do not change during wall placement */
    @Override
    public void onTurnChanged(Player previous, Player current) {
    }

    /* Creates the column on the left with the buttons and the wall counter */
    private JPanel createButtonColumn() {
        m_fixedButton = createButton("Placement fixe", BUTTON_WIDTH);
        m_randomButton = createButton("Placement aléatoire", BUTTON_WIDTH);
        m_manualButton = createButton("Placement manuel", BUTTON_WIDTH);
        m_startButton = createButton("Démarrer", BUTTON_WIDTH);

        m_wallCounter = new JLabel("Murs posés : 0 / " + Game.PACMAN_WALL_COUNT);
        m_wallCounter.setFont(new Font("SansSerif", Font.BOLD, 14));
        m_wallCounter.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel leftColumnPanel = new FramePanel(new GridLayout(0, 1, 0, 15));

        leftColumnPanel.add(m_fixedButton);
        leftColumnPanel.add(m_randomButton);
        leftColumnPanel.add(m_manualButton);
        leftColumnPanel.add(m_wallCounter);
        leftColumnPanel.add(m_startButton);

        return leftColumnPanel;
    }

    /* Shows the number of placed walls: the game can start only with all the walls */
    private void updateWallCounter() {
        int wallValue = m_game.getBoard().getWalls().size();
        m_wallCounter.setText("Murs posés : " + wallValue + " / " + Game.PACMAN_WALL_COUNT);
        m_startButton.setEnabled(wallValue == Game.PACMAN_WALL_COUNT);
    }
}