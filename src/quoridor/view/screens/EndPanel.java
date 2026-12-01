package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.model.players.Player;
import quoridor.view.Theme;
import quoridor.view.components.PlayerInfoPanel;
import quoridor.model.Game;
import java.util.List;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class EndPanel extends JPanel {

    /* Color palette of the end screen */
    private static final Color BACKGROUND = new Color(0xEF, 0xE4, 0xD2);
    private static final Color PRIMARY = new Color(0x8B, 0x3A, 0x2B);
    private static final Color PRIMARY_HOVER = new Color(0xA5, 0x47, 0x34);
    private static final Color TEXT_LIGHT = new Color(0xFB, 0xF6, 0xEE);
    private static final Color TEXT_DARK = new Color(0x3B, 0x2A, 0x1A);
    private static final Color ACTION = new Color(0x3B, 0x2A, 0x1A);
    private static final Color ACTION_HOVER = new Color(0x5A, 0x41, 0x30);

    /* Wood frame around the winner title */
    private static final Color FRAME_COLOR = new Color(0x8A, 0x5A, 0x33);
    private static final Color FRAME_FILL = new Color(0xD9, 0xB2, 0x87);
    private static final int FRAME_THICKNESS = 8;
    private static final int FRAME_PADDING = 20;
    private static final int FRAME_ARC = 24;

    /* Navigation buttons */
    private JButton m_menuButton;
    private JButton m_restartButton;

    /* End screen elements */
    private JLabel m_winnerLabel;
    private JPanel m_playersGrid;

    /* The controller */
    private GameController m_controller;

    public EndPanel(GameController controller) {
        m_controller = controller;

        setLayout(new GridBagLayout());
        setBackground(BACKGROUND);

        /* Winner announcement label */
        m_winnerLabel = new JLabel("Partie terminée");
        m_winnerLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        m_winnerLabel.setForeground(TEXT_DARK);
        m_winnerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        /* Grid for player summary panels */
        m_playersGrid = new JPanel(new GridLayout(0, 2, 16, 16));
        m_playersGrid.setOpaque(false);

        /* Action buttons */
        m_menuButton = createButton("Menu", ACTION, ACTION_HOVER);
        m_restartButton = createButton("Rejouer", PRIMARY, PRIMARY_HOVER);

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
        m_restartButton.addActionListener(e -> controller.startGame());
        m_menuButton.addActionListener(e -> controller.goHome());
    }

    /* Creates a styled button with a custom base and hover color */
    private JButton createButton(String text, Color baseColor, Color hoverColor) {
        JButton button = new JButton(text);

        button.setPreferredSize(new Dimension(120, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 18));
        button.setBackground(baseColor);
        button.setForeground(TEXT_LIGHT);

        /* Remove default Swing focus and border styling */
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        /* Hand cursor on hover */
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        /* Hover color transition */
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    /* Updates the end panel with the results of the game */
    public void showResult(Game game) {
        /* Nothing to show without a game */
        if (game == null) {
            return;
        }

        /* The title announces the winner */
        Player winner = game.getWinner();
        if (winner != null) {
            m_winnerLabel.setText("Victoire de " + winner.getName() + " !");
        } else {
            m_winnerLabel.setText("Partie terminée");
        }

        /* Remove the panels of the previous game */
        m_playersGrid.removeAll();

        /* One panel per player, the winner is highlighted with the color of its pawn */
        List<Player> players = game.getPlayers();
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            PlayerInfoPanel playerPanel = new PlayerInfoPanel(player, Theme.getPawnColor(i));
            m_playersGrid.add(playerPanel);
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

                /* Dark wood outside */
                g2.setColor(FRAME_COLOR);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), FRAME_ARC, FRAME_ARC);

                /* Light wood inside */
                int inner = FRAME_ARC - 2 * FRAME_THICKNESS;
                g2.setColor(FRAME_FILL);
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