package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.view.Palette;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/* Settings screen: the player chooses the theme of the interface */
public class SettingsPanel extends BackgroundPanel {

    /* The title of the page and of the theme section */
    private JLabel m_titleLabel;
    private JLabel m_themeLabel;

    /* One toggle button per theme, kept to change their colors */
    private List<JToggleButton> m_themeButtons;

    /* The button to go back to the home screen */
    private JButton m_backButton;

    public SettingsPanel(GameController controller) {
        setLayout(new GridBagLayout());

        m_titleLabel = createLabel("Paramètres");

        m_themeLabel = new JLabel("Thème");
        m_themeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        /* One button per theme, in a row; only one can be selected */
        m_themeButtons = new ArrayList<>();
        ButtonGroup themeGroup = new ButtonGroup();
        Palette[] palettes = Theme.getPalettes();

        JPanel themeRow = new JPanel(new GridLayout(1, palettes.length, 8, 0));
        themeRow.setOpaque(false);

        for (Palette palette : palettes) {
            JToggleButton button = createToggleButton(palette.getName());

            /* The button of the current theme is selected at the start */
            button.setSelected(palette == Theme.getCurrent());

            /* A click changes the theme of the whole application */
            button.addActionListener(e -> controller.changeTheme(palette));

            themeGroup.add(button);
            m_themeButtons.add(button);
            themeRow.add(button);
        }

        m_backButton = createButton("Retour");
        m_backButton.addActionListener(e -> controller.goHome());

        /* The blocks one under the other */
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;

        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 40, 0);
        add(m_titleLabel, constraints);

        constraints.gridy = 1;
        constraints.insets = new Insets(0, 0, 8, 0);
        add(m_themeLabel, constraints);

        constraints.gridy = 2;
        constraints.insets = new Insets(0, 0, 40, 0);
        add(themeRow, constraints);

        constraints.gridy = 3;
        constraints.insets = new Insets(0, 0, 0, 0);
        add(m_backButton, constraints);

        /* Colors of the current theme */
        applyTheme();
    }

    /* Applies the colors of the current theme to the page */
    public void applyTheme() {
        Palette palette = Theme.getCurrent();

        setBackground(palette.getPage());
        m_titleLabel.setBackground(palette.getFrame());
        m_titleLabel.setForeground(palette.getTextOnButton());
        m_themeLabel.setForeground(palette.getText());

        for (JToggleButton button : m_themeButtons) {
            updateColors(button);
        }

        m_backButton.setBackground(palette.getAction());
        m_backButton.setForeground(palette.getTextOnButton());

        repaint();
    }

    /* Accent color if selected, light if not */
    private void updateColors(JToggleButton button) {
        Palette palette = Theme.getCurrent();

        if (button.isSelected()) {
            button.setBackground(palette.getAccent());
            button.setForeground(palette.getTextOnButton());
        }
        else {
            button.setBackground(palette.getUnselected());
            button.setForeground(palette.getText());
        }
    }

    /* Creates a button that stays selected, like in the config screen */
    private JToggleButton createToggleButton(String text) {
        JToggleButton button = new JToggleButton(text);
        button.setPreferredSize(new Dimension(160, 50));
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

        return button;
    }

    /* Creates an action button with a hover effect, its colors come from the theme */
    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(180, 50));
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

    /* Creates the big title of the page */
    private JLabel createLabel(String labelName) {
        JLabel label = new JLabel(labelName);
        label.setPreferredSize(new Dimension(300, 100));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 40));

        /* To show the background */
        label.setOpaque(true);
        return label;
    }
}