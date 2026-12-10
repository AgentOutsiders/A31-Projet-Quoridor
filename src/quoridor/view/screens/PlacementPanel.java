package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.model.Game;
import quoridor.model.GameObserver;
import quoridor.view.Palette;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;
import quoridor.view.components.BoardPanel;
import quoridor.view.components.FramePanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class PlacementPanel extends BackgroundPanel implements GameObserver {

    private BoardPanel m_boardPanel;
    private GameController m_controller;
    private Game m_game;
    private JButton m_fixedButton;
    private JButton m_randomButton;
    private JButton m_manualButton;
    private JLabel m_wallCounter;
    private JButton m_startButton;

    private static final int PACMAN_WALL_COUNT = 6;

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

    public void applyTheme() {
        setBackground(Theme.getCurrent().getPage());
        Palette palette = Theme.getCurrent();

        if (m_fixedButton != null) {
            m_fixedButton.setBackground(palette.getAction());
            m_fixedButton.setForeground(palette.getTextOnButton());
        }

        if (m_randomButton != null) {
            m_randomButton.setBackground(palette.getAction());
            m_randomButton.setForeground(palette.getTextOnButton());
        }

        if (m_manualButton != null) {
            m_manualButton.setBackground(palette.getAction());
            m_manualButton.setForeground(palette.getTextOnButton());
        }

        if (m_startButton != null) {
            m_startButton.setBackground(palette.getAction());
            m_startButton.setForeground(palette.getTextOnButton());
        }

        if (m_wallCounter != null) {
            m_wallCounter.setForeground(palette.getText());
        }

        repaint();
    }

    public void setGame(Game game) {
        m_game = game;
        m_boardPanel.setGame(game);
        m_boardPanel.setShowPlacementPreview(false);
        updateWallCounter();
    }

    /* Called by the game when the walls change: the board is drawn again */
    @Override
    public void onBoardUpdated() {
        m_boardPanel.repaint();
        updateWallCounter();
    }

    /* Nothing to do: a game cannot end while the walls are being placed */
    @Override
    public void onGameOver(String winnerName) {
    }

    private JPanel createButtonColumn() {
        m_fixedButton = createButton("Placement fixe");
        m_randomButton = createButton("Placement aléatoire");
        m_manualButton = createButton("Placement manuel");
        m_startButton = createButton("Démarrer");

        m_wallCounter = new JLabel("Murs posés : 0 / " + PACMAN_WALL_COUNT);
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

    /* Creates an action button with a hover effect, its colors come from the theme */
    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setPreferredSize(new Dimension(220, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 18));

        /* To remove the default Swing style */
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        /* The cursor changes to a hand when you hover over it */
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        /* Hover effect: the colors are read when the mouse moves, so they follow the theme */
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Theme.getCurrent().getActionHover());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Theme.getCurrent().getAction());
            }
        });

        return button;
    }

    /* Shows the number of placed walls: the game can start only with all the walls */
    private void updateWallCounter() {
        int wallValue = m_game.getBoard().getWalls().size();
        m_wallCounter.setText("Murs posés : " +  wallValue + " / " + PACMAN_WALL_COUNT);
        if (wallValue == PACMAN_WALL_COUNT) {
            m_startButton.setEnabled(true);
        } else {
            m_startButton.setEnabled(false);
        }

    }
}