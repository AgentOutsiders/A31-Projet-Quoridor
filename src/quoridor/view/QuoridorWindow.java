package quoridor.view;

import quoridor.controller.GameController;
import quoridor.view.screens.*;

import javax.swing.*;
import java.awt.*;

/* The main window: it shows one page at a time */
public class QuoridorWindow extends JFrame {

    /* Names of the pages */
    public static final String HOME = "Home";
    public static final String CONFIG = "Config";
    public static final String GAME = "Game";
    public static final String END = "End";
    public static final String SETTINGS = "Settings";
    public static final String PLACEMENT = "Placement";

    /* The layout that shows only one page at a time */
    private CardLayout m_cardLayout;

    /* The panel that holds all the pages */
    private JPanel m_container;

    /* The pages */
    private HomePanel m_homePanel;
    private ConfigPanel m_configPanel;
    private GamePanel m_gamePanel;
    private EndPanel m_endPanel;
    private SettingsPanel m_settingsPanel;
    private PlacementPanel m_placementPanel;

    public QuoridorWindow(GameController controller) {
        setTitle("Quoridor");

        setSize(1280, 900);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        m_cardLayout = new CardLayout();
        m_container = new JPanel(m_cardLayout);

        setContentPane(m_container);

        m_homePanel = new HomePanel(controller);
        m_configPanel = new ConfigPanel(controller);
        m_gamePanel = new GamePanel(controller);
        m_endPanel = new EndPanel(controller);
        m_settingsPanel = new SettingsPanel(controller);
        m_placementPanel = new PlacementPanel(controller);

        m_container.add(m_homePanel, HOME);
        m_container.add(m_configPanel, CONFIG);
        m_container.add(m_gamePanel, GAME);
        m_container.add(m_endPanel, END);
        m_container.add(m_settingsPanel, SETTINGS);
        m_container.add(m_placementPanel, PLACEMENT);

        showPage(HOME);

        setVisible(true);
    }

    /* To show the page with the given name */
    public void showPage(String name) {
        m_cardLayout.show(m_container, name);
    }

    /* Applies the current theme to all the pages */
    public void applyTheme() {
        m_homePanel.applyTheme();
        m_configPanel.applyTheme();
        m_gamePanel.applyTheme();
        m_endPanel.applyTheme();
        m_settingsPanel.applyTheme();
        m_placementPanel.applyTheme();
    }

    /* To give the config page to the controller */
    public ConfigPanel getConfigPanel() {
        return this.m_configPanel;
    }

    /* To give the game page to the controller */
    public GamePanel getGamePanel() {
        return this.m_gamePanel;
    }

    /* To give the end page to the controller */
    public EndPanel getEndPanel() {
        return this.m_endPanel;
    }

    /* To give the placement page to the controller */
    public PlacementPanel getPlacementPanel() {
        return this.m_placementPanel;
    }
}