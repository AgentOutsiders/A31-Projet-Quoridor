package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.model.BotDifficulty;
import quoridor.model.GameMode;
import quoridor.view.Palette;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/* Config screen: the player chooses the parameters of the game */
public class ConfigPanel extends BackgroundPanel {

    /* Game mode choice */
    private JToggleButton m_classicButton;
    private JToggleButton m_pacmanButton;

    /* Grid size choice */
    private JToggleButton m_grid9Button;
    private JToggleButton m_grid11Button;

    /* Number of walls choice */
    private JToggleButton m_wall8Button;
    private JToggleButton m_wall10Button;
    private JToggleButton m_wall12Button;

    /* Number of players choice */
    private JToggleButton m_player2Button;
    private JToggleButton m_player4Button;
    private JToggleButton m_player5Button;

    /* Opponent choice */
    private JToggleButton m_humanButton;
    private JToggleButton m_computerButton;

    /* Computer difficulty choice */
    private JToggleButton m_easyButton;
    private JToggleButton m_hardButton;

    /* Groups of buttons whose selection can be cleared */
    private ButtonGroup m_wallGroup;
    private ButtonGroup m_playerGroup;
    private ButtonGroup m_opponentGroup;
    private ButtonGroup m_difficultyGroup;

    /* Action buttons */
    private JButton m_startButton;
    private JButton m_backButton;

    /* All the toggle buttons and section titles, kept to change their colors with the theme */
    private List<JToggleButton> m_toggleButtons;
    private List<JLabel> m_sectionLabels;

    public ConfigPanel(GameController controller) {
        setLayout(new GridBagLayout());

        m_toggleButtons = new ArrayList<>();
        m_sectionLabels = new ArrayList<>();

        /* We create the buttons */
        m_classicButton = createToggleButton("Classique");
        m_pacmanButton = createToggleButton("Pacman");

        m_grid9Button = createToggleButton("9 x 9");
        m_grid11Button = createToggleButton("11 x 11");

        m_wall8Button = createToggleButton("8");
        m_wall10Button = createToggleButton("10");
        m_wall12Button = createToggleButton("12");

        m_player2Button = createToggleButton("2");
        m_player4Button = createToggleButton("4");
        m_player5Button = createToggleButton("5");

        m_humanButton = createToggleButton("Humain");
        m_computerButton = createToggleButton("Ordinateur");

        m_easyButton = createToggleButton("Facile");
        m_hardButton = createToggleButton("Difficile");

        m_startButton = createButton("Lancer la partie");
        m_backButton = createButton("Retour");

        /* Only one button can be selected in each group */
        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(m_classicButton);
        modeGroup.add(m_pacmanButton);

        ButtonGroup gridGroup = new ButtonGroup();
        gridGroup.add(m_grid9Button);
        gridGroup.add(m_grid11Button);

        m_wallGroup = new ButtonGroup();
        m_wallGroup.add(m_wall8Button);
        m_wallGroup.add(m_wall10Button);
        m_wallGroup.add(m_wall12Button);

        m_playerGroup = new ButtonGroup();
        m_playerGroup.add(m_player2Button);
        m_playerGroup.add(m_player4Button);
        m_playerGroup.add(m_player5Button);

        m_opponentGroup = new ButtonGroup();
        m_opponentGroup.add(m_humanButton);
        m_opponentGroup.add(m_computerButton);

        m_difficultyGroup = new ButtonGroup();
        m_difficultyGroup.add(m_easyButton);
        m_difficultyGroup.add(m_hardButton);

        /* Default choices */
        m_classicButton.setSelected(true);
        m_grid9Button.setSelected(true);
        m_wall10Button.setSelected(true);
        m_player2Button.setSelected(true);
        m_humanButton.setSelected(true);

        /* When the mode, the number of players or the opponent changes, we update the other options */
        m_classicButton.addActionListener(e -> updateOptions());
        m_pacmanButton.addActionListener(e -> updateOptions());
        m_player2Button.addActionListener(e -> updateOptions());
        m_player4Button.addActionListener(e -> updateOptions());
        m_player5Button.addActionListener(e -> updateOptions());
        m_humanButton.addActionListener(e -> updateOptions());
        m_computerButton.addActionListener(e -> updateOptions());

        /* The rows of buttons: one column per button, all the same width */
        JPanel modeRow = new JPanel(new GridLayout(1, 2, 8, 0));
        modeRow.setOpaque(false);
        modeRow.add(m_classicButton);
        modeRow.add(m_pacmanButton);

        JPanel gridRow = new JPanel(new GridLayout(1, 2, 8, 0));
        gridRow.setOpaque(false);
        gridRow.add(m_grid9Button);
        gridRow.add(m_grid11Button);

        JPanel wallRow = new JPanel(new GridLayout(1, 3, 8, 0));
        wallRow.setOpaque(false);
        wallRow.add(m_wall8Button);
        wallRow.add(m_wall10Button);
        wallRow.add(m_wall12Button);

        JPanel playerRow = new JPanel(new GridLayout(1, 3, 8, 0));
        playerRow.setOpaque(false);
        playerRow.add(m_player2Button);
        playerRow.add(m_player4Button);
        playerRow.add(m_player5Button);

        JPanel opponentRow = new JPanel(new GridLayout(1, 2, 8, 0));
        opponentRow.setOpaque(false);
        opponentRow.add(m_humanButton);
        opponentRow.add(m_computerButton);

        JPanel difficultyRow = new JPanel(new GridLayout(1, 2, 8, 0));
        difficultyRow.setOpaque(false);
        difficultyRow.add(m_easyButton);
        difficultyRow.add(m_hardButton);

        JPanel actionRow = new JPanel(new GridLayout(1, 2, 8, 0));
        actionRow.setOpaque(false);
        actionRow.add(m_backButton);
        actionRow.add(m_startButton);

        /* We place the sections on the page, one per line */
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.insets = new Insets(0, 0, 24, 0);

        constraints.gridy = 0;
        add(createSection("Mode de jeu", modeRow), constraints);

        constraints.gridy = 1;
        add(createSection("Taille de la grille", gridRow), constraints);

        constraints.gridy = 2;
        add(createSection("Murs par joueur", wallRow), constraints);

        constraints.gridy = 3;
        add(createSection("Nombre de joueurs", playerRow), constraints);

        constraints.gridy = 4;
        add(createSection("Adversaire", opponentRow), constraints);

        constraints.gridy = 5;
        add(createSection("Difficulté de l'ordinateur", difficultyRow), constraints);

        /* The action buttons, with more space above them */
        constraints.gridy = 6;
        constraints.insets = new Insets(16, 0, 0, 0);
        add(actionRow, constraints);

        /* Button actions */
        m_startButton.addActionListener(e -> controller.startGame());
        m_backButton.addActionListener(e -> controller.goHome());

        /* We apply the rules and the colors once at the start */
        updateOptions();
        applyTheme();
    }

    /* Applies the colors of the current theme to the page */
    public void applyTheme() {
        Palette palette = Theme.getCurrent();

        setBackground(palette.getPage());

        for (JLabel label : m_sectionLabels) {
            label.setForeground(palette.getText());
        }

        for (JToggleButton button : m_toggleButtons) {
            updateColors(button);
        }

        m_startButton.setBackground(palette.getAction());
        m_startButton.setForeground(palette.getTextOnButton());
        m_backButton.setBackground(palette.getAction());
        m_backButton.setForeground(palette.getTextOnButton());

        repaint();
    }

    /* Creates a section: a title above a row of buttons */
    private JPanel createSection(String title, JPanel row) {
        JPanel section = new JPanel(new BorderLayout(0, 8));
        section.setOpaque(false);

        /* The title of the section, kept for the theme */
        JLabel label = new JLabel(title);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        m_sectionLabels.add(label);

        /* Title on top, row below */
        section.add(label, BorderLayout.NORTH);
        section.add(row, BorderLayout.CENTER);

        return section;
    }

    /* Creates a button that stays selected, with the colors of the theme */
    private JToggleButton createToggleButton(String text) {
        JToggleButton button = new JToggleButton(text);

        /* Small width: the layout stretches the buttons to fill the row */
        button.setPreferredSize(new Dimension(120, 50));
        button.setFont(new Font("SansSerif", Font.BOLD, 18));

        /* To remove the default Swing style */
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(true);

        /* The cursor changes to a hand when you hover over it */
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        /* Each time the button is selected or unselected, we update its colors */
        button.addItemListener(e -> updateColors(button));

        /* Kept for the theme */
        m_toggleButtons.add(button);

        return button;
    }

    /* Creates an action button with a hover effect, its colors come from the theme */
    private JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setPreferredSize(new Dimension(120, 50));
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

    /* Disabled if not available, accent color if selected, light if not */
    private void updateColors(JToggleButton button) {
        Palette palette = Theme.getCurrent();

        if (!button.isEnabled()) {
            button.setBackground(palette.getDisabled());
            button.setForeground(palette.getDisabledText());
        }
        else if (button.isSelected()) {
            button.setBackground(palette.getAccent());
            button.setForeground(palette.getTextOnButton());
        }
        else {
            button.setBackground(palette.getUnselected());
            button.setForeground(palette.getText());
        }
    }

    /* Enables, disables or forces the options depending on the mode and the number of players */
    private void updateOptions() {
        boolean pacman = m_pacmanButton.isSelected();

        if (pacman) {
            /* Pacman: 9 x 9 grid, 5 players, and no walls or opponent choice */
            m_grid9Button.setSelected(true);
            m_wallGroup.clearSelection();
            m_player5Button.setSelected(true);
            m_opponentGroup.clearSelection();
        }
        else {
            /* Classic: back to the default choices if nothing is selected */
            if (m_wallGroup.getSelection() == null) {
                m_wall10Button.setSelected(true);
            }
            /* 5 players only exists in Pacman mode */
            if (m_playerGroup.getSelection() == null || m_player5Button.isSelected()) {
                m_player2Button.setSelected(true);
            }
            if (m_opponentGroup.getSelection() == null) {
                m_humanButton.setSelected(true);
            }
        }

        /* No computer with 4 players */
        boolean fourPlayers = m_player4Button.isSelected();
        if (fourPlayers) {
            m_humanButton.setSelected(true);
        }

        /* Difficulty: easy by default against the computer, nothing otherwise */
        boolean computer = m_computerButton.isSelected();
        if (computer && m_difficultyGroup.getSelection() == null) {
            m_easyButton.setSelected(true);
        }
        else if (!computer) {
            m_difficultyGroup.clearSelection();
        }

        /* Difficulty: only against the computer */
        m_easyButton.setEnabled(computer);
        m_hardButton.setEnabled(computer);

        /* Grid, walls and players: only in classic mode */
        m_grid11Button.setEnabled(!pacman);
        m_wall8Button.setEnabled(!pacman);
        m_wall10Button.setEnabled(!pacman);
        m_wall12Button.setEnabled(!pacman);
        m_player2Button.setEnabled(!pacman);
        m_player4Button.setEnabled(!pacman);

        /* 5 players: only in Pacman mode */
        m_player5Button.setEnabled(pacman);

        /* Opponent: only in classic mode, computer only with 2 players */
        m_humanButton.setEnabled(!pacman);
        m_computerButton.setEnabled(!pacman && !fourPlayers);

        /* We refresh the colors of all the toggle buttons */
        for (JToggleButton button : m_toggleButtons) {
            updateColors(button);
        }
    }

    /* Size of the grid given by the selected button */
    public int getGridSize() {
        if (m_grid9Button.isSelected()) {
            return 9;
        }
        return 11;
    }

    /* Number of walls per player, 0 in Pacman mode */
    public int getWallCount() {
        if (m_pacmanButton.isSelected()) {
            return 0;
        }
        if (m_wall8Button.isSelected()) {
            return 8;
        }
        if (m_wall10Button.isSelected()) {
            return 10;
        }
        return 12;
    }

    /* Game mode given by the selected button */
    public GameMode getGameMode() {
        if (m_pacmanButton.isSelected()) {
            return GameMode.PACMAN;
        }
        return GameMode.CLASSIC;
    }

    /* Number of players given by the selected button */
    public int getPlayerCount() {
        if (m_player2Button.isSelected()) {
            return 2;
        }
        if (m_player4Button.isSelected()) {
            return 4;
        }
        return 5;
    }

    /* True if the second player is the computer */
    public boolean isComputerOpponent() {
        return m_computerButton.isSelected();
    }

    /* Difficulty of the computer given by the selected button */
    public BotDifficulty getBotDifficulty() {
        if (m_easyButton.isSelected()) {
            return BotDifficulty.EASY;
        }
        return BotDifficulty.HARD;
    }
}