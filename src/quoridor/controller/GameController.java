package quoridor.controller;

import quoridor.model.Game;
import quoridor.model.GameMode;
import quoridor.model.BotDifficulty;
import quoridor.model.board.Position;
import quoridor.model.board.Wall;
import quoridor.view.Palette;
import quoridor.view.QuoridorWindow;
import quoridor.view.Theme;
import quoridor.view.screens.ConfigPanel;
import quoridor.view.screens.GamePanel;
import quoridor.view.screens.PlacementPanel;

/* The controller: receives the actions of the player, updates the game and changes the page */
public class GameController {

    /* Time before the computer plays, so the human can see each move, in milliseconds */
    private static final int BOT_DELAY = 700;

    /* True while the players place the walls in Pacman mode: the pawns cannot move */
    private boolean m_isPlacingWalls;

    /* True when the player chose the manual placement: a click in a corridor adds or removes a wall */
    private boolean m_isManualPlacement;

    /* The window, to change the displayed page */
    private QuoridorWindow m_quoridorWindow;

    /* The current game, created when the player starts a game */
    private Game m_game;

    /* To give the window to the controller after its creation */
    public void setWindow(QuoridorWindow quoridorWindow) {
        this.m_quoridorWindow = quoridorWindow;
    }

    /* Called when the player clicks on "Jouer" */
    public void play() {
        m_quoridorWindow.showPage(QuoridorWindow.CONFIG);
    }

    /* Called when the player clicks on "Quitter" */
    public void quit() {
        m_quoridorWindow.dispose();
    }

    /* Called when the player clicks on "Paramètres" */
    public void openSettings() {
        m_quoridorWindow.showPage(QuoridorWindow.SETTINGS);
    }

    /* Called when the player chooses a theme in the settings screen */
    public void changeTheme(Palette palette) {
        Theme.setCurrent(palette);
        m_quoridorWindow.applyTheme();
    }

    /* Called when the player clicks on "Retour" or "Menu" and goes back to the home screen */
    public void goHome() {
        m_quoridorWindow.showPage(QuoridorWindow.HOME);
    }

    /* Called when the player clicks on "Lancer la partie" */
    public void startGame() {
        ConfigPanel configPanel = m_quoridorWindow.getConfigPanel();

        GameMode gameMode = configPanel.getGameMode();
        int gridSize = configPanel.getGridSize();
        int wallCount = configPanel.getWallCount();
        int playerCount = configPanel.getPlayerCount();
        boolean computerOpponent = configPanel.isComputerOpponent();
        BotDifficulty botDifficulty = configPanel.getBotDifficulty();

        this.m_game = new Game(gridSize, wallCount, gameMode, playerCount, computerOpponent, botDifficulty);

        if (gameMode == GameMode.PACMAN) {
            PlacementPanel placementPanel = m_quoridorWindow.getPlacementPanel();
            m_game.addObserver(placementPanel);

            /* Each Pacman game starts without the manual placement */
            m_isPlacingWalls = true;
            m_isManualPlacement = false;

            placementPanel.setGame(this.m_game);
            m_quoridorWindow.showPage(QuoridorWindow.PLACEMENT);
        } else {
            showGameScreen();
        }
    }

    /* Called when the player clicks on a cell: moves the current pawn */
    public void onCellClicked(Position position) {
        /* No game, or the computer is playing or the walls are being placed: the click is ignored */
        if (m_game == null || m_game.isBotTurn() || m_isPlacingWalls) {
            return;
        }

        boolean success = m_game.moveCurrentPlayer(position);
        if (success) {
            playBotTurnLater();
        }
    }

    /* Called when the player clicks on a corridor: places or removes a wall in manual placement, places a wall during the game */
    public void onWallClicked(Wall wall) {
        /* On the placement page, only the manual placement can change the walls */
        if (m_isPlacingWalls) {
            if (m_isManualPlacement) {
                m_game.togglePacmanPlacementWall(wall);
            }
            return;
        }

        /* No game, or the computer is playing: the click is ignored */
        if (m_game == null || m_game.isBotTurn()) {
            return;
        }

        boolean success = m_game.placeWallForCurrentPlayer(wall);
        if (success) {
            playBotTurnLater();
        }
    }

    /* Called when the game is over to display the end screen */
    public void endGame(String winnerName) {
        this.m_quoridorWindow.getEndPanel().showResult(this.m_game, winnerName);
        this.m_quoridorWindow.showPage(QuoridorWindow.END);
    }

    /* If the computer must play, it plays after a short delay */
    private void playBotTurnLater() {
        if (!m_game.isBotTurn()) {
            return;
        }

        javax.swing.Timer timer = new javax.swing.Timer(BOT_DELAY, e -> m_game.playBotTurn());
        timer.setRepeats(false);
        timer.start();
    }

    /* Called when the player clicks on "Placement fixe": places the walls at fixed positions */
    public void onFixedWallsClicked() {
        this.m_isManualPlacement = false;
        this.m_game.setupFixedPacmanWalls();
    }

    /* Called when the player clicks on "Placement aléatoire": places the walls at random positions */
    public void onRandomWallsClicked() {
        this.m_isManualPlacement = false;
        this.m_game.setupRandomPacmanWalls();
    }

    /* Called when the player clicks on "Placement manuel": removes the walls, the player places them by clicking */
    public void onManualWallsClicked() {
        this.m_isManualPlacement = true;
        this.m_game.clearPacmanWalls();
    }

    /* Shows the game page: called at the start of a classic game, or after the walls are placed in Pacman mode */
    public void showGameScreen() {
        /* The game page observes the game, to redraw the board after each move */
        GamePanel gamePanel = m_quoridorWindow.getGamePanel();
        m_game.addObserver(gamePanel);

        m_isPlacingWalls = false;

        /* We give the game to the game page, then we show it */
        gamePanel.setGame(this.m_game);
        m_quoridorWindow.showPage(QuoridorWindow.GAME);
    }
}
