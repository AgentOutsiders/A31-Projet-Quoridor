package quoridor.view.screens;

import quoridor.controller.GameController;
import quoridor.view.Palette;
import quoridor.view.Theme;
import quoridor.view.components.BackgroundPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/* Home screen: the title and the main buttons */
public class HomePanel extends BackgroundPanel {

    /* The title and the buttons, kept to change their colors with the theme */
    private JLabel m_titleLabel;
    private JButton m_playButton;
    private JButton m_settingsButton;
    private JButton m_quitButton;

    public HomePanel(GameController controller) {
        setLayout(new GridBagLayout());

        m_titleLabel = createLabel("Quoridor");
        m_playButton = createButton("Jouer");
        m_settingsButton = createButton("Paramètres");
        m_quitButton = createButton("Quitter");

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;

        /* The title with a big space below it */
        constraints.gridy = 0;
        constraints.insets = new Insets(0, 0, 40, 0);
        add(m_titleLabel, constraints);

        /* Normal space between the buttons */
        constraints.insets = new Insets(10, 0, 10, 0);

        /* The play button */
        constraints.gridy = 1;
        add(m_playButton, constraints);

        /* The settings button */
        constraints.gridy = 2;
        add(m_settingsButton,constraints);

        /* The quit button */
        constraints.gridy = 3;
        add(m_quitButton, constraints);

        /* Button actions */
        m_playButton.addActionListener(e -> controller.play());
        m_settingsButton.addActionListener(e -> controller.openSettings());
        m_quitButton.addActionListener(e -> controller.quit());

        /* Colors of the current theme */
        applyTheme();
    }

    /* Applies the colors of the current theme to the page */
    public void applyTheme() {
        Palette palette = Theme.getCurrent();

        setBackground(palette.getPage());

        m_titleLabel.setBackground(palette.getFrame());
        m_titleLabel.setForeground(palette.getTextOnButton());

        m_playButton.setBackground(palette.getAccent());
        m_playButton.setForeground(palette.getTextOnButton());

        m_settingsButton.setBackground(palette.getAccent());
        m_settingsButton.setForeground(palette.getTextOnButton());

        m_quitButton.setBackground(palette.getAccent());
        m_quitButton.setForeground(palette.getTextOnButton());

        repaint();
    }

    /* Creates a big button with a hover effect, its colors come from the theme */
    private JButton createButton(String buttonName) {
        JButton button = new JButton(buttonName);
        button.setPreferredSize(new Dimension(220, 60));
        button.setFont(new Font("SansSerif", Font.BOLD, 24));

        /* To remove the default Swing style */
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);

        /* The cursor changes to a hand when you hover over it */
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        /* Hover effect: the colors are read when the mouse moves, so they follow the theme */
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(Theme.getCurrent().getAccentHover());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(Theme.getCurrent().getAccent());
            }
        });

        return button;
    }

    /* Creates the big title of the page */
    private JLabel createLabel(String labelName) {
        JLabel label = new JLabel(labelName);
        label.setPreferredSize(new Dimension(400, 100));
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 40));

        /* To show the background */
        label.setOpaque(true);
        return label;
    }
}