package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.model.Game;
import quoridor.model.GameObserver;
import quoridor.view.Palette;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;
import quoridor.view.components.BoardPanel;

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

    public PlacementPanel(GameController controller) {
        m_controller = controller;
        setLayout(new GridBagLayout());

        m_boardPanel = new BoardPanel(m_controller);
        JPanel leftColumnPanel = createButtonColumn();

        GridBagConstraints mainConstraints = new GridBagConstraints();
        mainConstraints.insets = new Insets(20, 20, 20, 20);

        mainConstraints.gridx = 0;
        mainConstraints.gridy = 0;
        mainConstraints.weightx = 0.2;
        mainConstraints.weighty = 1.0;
        add(leftColumnPanel, mainConstraints);

        mainConstraints.gridx = 1;
        mainConstraints.weightx = 0.8;
        add(m_boardPanel, mainConstraints);

        applyTheme();
        m_fixedButton.addActionListener(e -> controller.onFixedWallsClicked());
        m_randomButton.addActionListener(e -> controller.onRandomWallsClicked());
        m_manualButton.addActionListener(e -> controller.play());
        m_startButton.addActionListener(e -> controller.play());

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
            m_wallCounter.setForeground(palette.getTextOnButton());
        }

        repaint();
    }


    public void setGame(Game game) {
        m_game = game;
        m_boardPanel.setGame(game);
    }

    /* Called by the game when the walls change: the board is drawn again */
    @Override
    public void onBoardUpdated() {
        m_boardPanel.repaint();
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

        m_wallCounter = new JLabel("Murs posés : 6 / 6");
        m_wallCounter.setFont(new Font("SansSerif", Font.BOLD, 14));
        m_wallCounter.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel leftColumnPanel = new JPanel(new GridLayout(0, 1, 0, 15));
        leftColumnPanel.setOpaque(false);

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
}